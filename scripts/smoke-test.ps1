param(
    [string]$IdentityBaseUrl = "http://localhost:8081",
    [string]$QueryBaseUrl = "http://localhost:8082",
    [string]$AdminEmail = "admin@gmail.com",
    [string]$AdminPassword = "Password@123",
    [switch]$RegisterAdminIfMissing
)

$ErrorActionPreference = "Stop"

function Invoke-Api {
    param(
        [string]$Method,
        [string]$Uri,
        [hashtable]$Headers,
        [object]$Body
    )

    $params = @{ Method = $Method; Uri = $Uri }
    if ($Headers) { $params.Headers = $Headers }
    if ($null -ne $Body) {
        $params.ContentType = "application/json"
        $params.Body = ($Body | ConvertTo-Json -Depth 10 -Compress)
    }

    Invoke-RestMethod @params
}

function Get-ErrorBody {
    param($ErrorRecord)

    $body = $null
    if ($ErrorRecord.Exception.Response) {
        try {
            $stream = $ErrorRecord.Exception.Response.GetResponseStream()
            if ($stream) {
                $reader = New-Object System.IO.StreamReader($stream)
                $body = $reader.ReadToEnd()
            }
        } catch {}
    }

    return $body
}

function Try-Step {
    param(
        [string]$Name,
        [scriptblock]$Action
    )

    try {
        $response = & $Action
        [pscustomobject]@{ Name = $Name; Ok = $true; Response = $response }
    } catch {
        [pscustomobject]@{
            Name = $Name
            Ok = $false
            Error = $_.Exception.Message
            Body = Get-ErrorBody $_
        }
    }
}

function Wait-ForHealth {
    param(
        [string]$Name,
        [string]$Url,
        [int]$MaxAttempts = 12,
        [int]$DelaySeconds = 3
    )

    for ($attempt = 1; $attempt -le $MaxAttempts; $attempt++) {
        $result = Try-Step $Name { Invoke-Api -Method Get -Uri $Url }
        if ($result.Ok -and $result.Response.status -eq "UP") {
            return $result
        }
        Start-Sleep -Seconds $DelaySeconds
    }

    return $result
}

$results = @()
$identityHealth = Wait-ForHealth -Name "identity-health" -Url "$IdentityBaseUrl/actuator/health"
$queryHealth = Wait-ForHealth -Name "query-health" -Url "$QueryBaseUrl/actuator/health"
$results += $identityHealth
$results += $queryHealth

$login = Try-Step "admin-login" {
    Invoke-Api -Method Post -Uri "$IdentityBaseUrl/api/v1/public/login" -Body @{
        emailId = $AdminEmail
        password = $AdminPassword
    }
}
$results += $login

if (-not $login.Ok -and $RegisterAdminIfMissing) {
    $register = Try-Step "admin-register" {
        Invoke-Api -Method Post -Uri "$IdentityBaseUrl/api/v1/public/register" -Body @{
            username = "Admin User"
            emailId = $AdminEmail
            department = "ENGINEERING"
            phoneNumber = ("9{0}" -f (Get-Random -Minimum 100000000 -Maximum 999999999))
            password = $AdminPassword
        }
    }
    $results += $register

    $login = Try-Step "admin-login-after-register" {
        Invoke-Api -Method Post -Uri "$IdentityBaseUrl/api/v1/public/login" -Body @{
            emailId = $AdminEmail
            password = $AdminPassword
        }
    }
    $results += $login
}

if (-not $login.Ok) {
    $results | ConvertTo-Json -Depth 10
    exit 1
}

$token = $login.Response.data.accessToken
$authHeaders = @{ Authorization = "Bearer $token" }

$results += Try-Step "admin-profile" {
    Invoke-Api -Method Get -Uri "$IdentityBaseUrl/api/v1/profile" -Headers $authHeaders
}

$categoryName = "Legal"
$categoryList = Try-Step "category-list" {
    Invoke-Api -Method Get -Uri "$QueryBaseUrl/api/v1/queries/categories" -Headers $authHeaders
}
$results += $categoryList

$existingCategory = $null
if ($categoryList.Ok) {
    $existingCategory = $categoryList.Response.data | Where-Object { $_.categoryName -eq $categoryName } | Select-Object -First 1
}

if ($null -ne $existingCategory) {
    $results += [pscustomobject]@{
        Name = "category-create"
        Ok = $true
        Response = [pscustomobject]@{
            message = "Category already exists"
            data = $existingCategory
        }
    }
} else {
    $results += Try-Step "category-create" {
        Invoke-Api -Method Post -Uri "$QueryBaseUrl/api/v1/admin/categories" -Headers $authHeaders -Body @{
            categoryName = $categoryName
            categoryIcon = "LG"
            categoryDescription = "Legal review and compliance questions"
        }
    }
}

$queryCreate = Try-Step "query-create" {
    Invoke-Api -Method Post -Uri "$QueryBaseUrl/api/v1/queries" -Headers $authHeaders -Body @{
        title = "Smoke Test Query"
        description = "Created by scripts/smoke-test.ps1"
        categoryName = $categoryName
        priority = "HIGH"
    }
}
$results += $queryCreate

if ($queryCreate.Ok) {
    $queryId = $queryCreate.Response.data.queryId

    $results += Try-Step "query-list" {
        Invoke-Api -Method Get -Uri "$QueryBaseUrl/api/v1/queries?page=0&size=10" -Headers $authHeaders
    }

    $results += Try-Step "query-detail" {
        Invoke-Api -Method Get -Uri "$QueryBaseUrl/api/v1/queries/$queryId" -Headers $authHeaders
    }

    $results += Try-Step "admin-queries" {
        Invoke-Api -Method Get -Uri "$QueryBaseUrl/api/v1/admin/queries?page=0&size=10" -Headers $authHeaders
    }
}

$deleteScenarioStamp = Get-Date -Format 'yyyyMMddHHmmss'
$deleteUserEmail = "delete-smoke-$deleteScenarioStamp@example.com"
$deleteUserPassword = "Password@123"
$deleteUserPhone = "8{0}" -f (Get-Random -Minimum 100000000 -Maximum 999999999)
$deleteUserHeaders = $null
$deleteUserId = $null
$deleteQueryId = $null

$deleteUserRegister = Try-Step "delete-user-register" {
    Invoke-Api -Method Post -Uri "$IdentityBaseUrl/api/v1/public/register" -Body @{
        username = "Delete Smoke"
        emailId = $deleteUserEmail
        department = "ENGINEERING"
        phoneNumber = $deleteUserPhone
        password = $deleteUserPassword
    }
}
$results += $deleteUserRegister

if ($deleteUserRegister.Ok) {
    $deleteUserLogin = Try-Step "delete-user-login" {
        Invoke-Api -Method Post -Uri "$IdentityBaseUrl/api/v1/public/login" -Body @{
            emailId = $deleteUserEmail
            password = $deleteUserPassword
        }
    }
    $results += $deleteUserLogin

    if ($deleteUserLogin.Ok) {
        $deleteUserHeaders = @{ Authorization = "Bearer $($deleteUserLogin.Response.data.accessToken)" }

        $deleteUserProfile = Try-Step "delete-user-profile" {
            Invoke-Api -Method Get -Uri "$IdentityBaseUrl/api/v1/profile" -Headers $deleteUserHeaders
        }
        $results += $deleteUserProfile

        if ($deleteUserProfile.Ok) {
            $deleteUserId = $deleteUserProfile.Response.data.id

            $deleteUserQueryCreate = Try-Step "delete-user-query-create" {
                Invoke-Api -Method Post -Uri "$QueryBaseUrl/api/v1/queries" -Headers $deleteUserHeaders -Body @{
                    title = "Delete Smoke Query"
                    description = "Verifies delete cascade in scripts/smoke-test.ps1"
                    categoryName = $categoryName
                    priority = "HIGH"
                }
            }
            $results += $deleteUserQueryCreate

            if ($deleteUserQueryCreate.Ok) {
                $deleteQueryId = $deleteUserQueryCreate.Response.data.queryId

                $deleteUserResult = Try-Step "delete-user-admin-delete" {
                    Invoke-Api -Method Delete -Uri "$IdentityBaseUrl/api/v1/admin/users/$deleteUserId" -Headers $authHeaders
                }
                $results += $deleteUserResult

                if ($deleteUserResult.Ok) {
                    try {
                        Invoke-Api -Method Get -Uri "$IdentityBaseUrl/api/v1/profile" -Headers $deleteUserHeaders | Out-Null
                        $results += [pscustomobject]@{
                            Name = "delete-user-profile-invalidated"
                            Ok = $false
                            Error = "Deleted user token still returned a profile response"
                            Body = $null
                        }
                    } catch {
                        $status = $null
                        if ($_.Exception.Response) {
                            $status = [int]$_.Exception.Response.StatusCode
                        }
                        $results += [pscustomobject]@{
                            Name = "delete-user-profile-invalidated"
                            Ok = ($status -eq 401)
                            Response = [pscustomobject]@{ status = $status }
                            Error = if ($status -eq 401) { $null } else { $_.Exception.Message }
                            Body = Get-ErrorBody $_
                        }
                    }

                    $deleteUserQueryList = Try-Step "delete-user-query-list-empty" {
                        Invoke-Api -Method Get -Uri "$QueryBaseUrl/api/v1/queries?page=0&size=10" -Headers $deleteUserHeaders
                    }
                    if ($deleteUserQueryList.Ok) {
                        $remainingQueries = @($deleteUserQueryList.Response.data.queries).Count
                        $deleteUserQueryList | Add-Member -NotePropertyName Ok -NotePropertyValue ($remainingQueries -eq 0) -Force
                        $deleteUserQueryList | Add-Member -NotePropertyName Response -NotePropertyValue ([pscustomobject]@{ remainingQueries = $remainingQueries }) -Force
                        if ($remainingQueries -ne 0) {
                            $deleteUserQueryList | Add-Member -NotePropertyName Error -NotePropertyValue "Deleted user still has queries visible" -Force
                        }
                    }
                    $results += $deleteUserQueryList

                    $adminUserListAfterDelete = Try-Step "delete-user-admin-list-check" {
                        Invoke-Api -Method Get -Uri "$IdentityBaseUrl/api/v1/admin/users?page=0&size=100" -Headers $authHeaders
                    }
                    if ($adminUserListAfterDelete.Ok) {
                        $userStillListed = @($adminUserListAfterDelete.Response.data | Where-Object { $_.id -eq $deleteUserId }).Count -gt 0
                        $adminUserListAfterDelete | Add-Member -NotePropertyName Ok -NotePropertyValue (-not $userStillListed) -Force
                        $adminUserListAfterDelete | Add-Member -NotePropertyName Response -NotePropertyValue ([pscustomobject]@{ userStillListed = $userStillListed }) -Force
                        if ($userStillListed) {
                            $adminUserListAfterDelete | Add-Member -NotePropertyName Error -NotePropertyValue "Deleted user still appears in admin user list" -Force
                        }
                    }
                    $results += $adminUserListAfterDelete

                    $adminQueryListAfterDelete = Try-Step "delete-user-admin-query-check" {
                        Invoke-Api -Method Get -Uri "$QueryBaseUrl/api/v1/admin/queries?page=0&size=100" -Headers $authHeaders
                    }
                    if ($adminQueryListAfterDelete.Ok) {
                        $queryStillListed = @($adminQueryListAfterDelete.Response.data.queries | Where-Object { $_.queryId -eq $deleteQueryId }).Count -gt 0
                        $adminQueryListAfterDelete | Add-Member -NotePropertyName Ok -NotePropertyValue (-not $queryStillListed) -Force
                        $adminQueryListAfterDelete | Add-Member -NotePropertyName Response -NotePropertyValue ([pscustomobject]@{ queryStillListed = $queryStillListed }) -Force
                        if ($queryStillListed) {
                            $adminQueryListAfterDelete | Add-Member -NotePropertyName Error -NotePropertyValue "Deleted user's query still appears in admin query list" -Force
                        }
                    }
                    $results += $adminQueryListAfterDelete
                }
            }
        }
    }
}

$results | ConvertTo-Json -Depth 10

if ($results.Where({ -not $_.Ok }).Count -gt 0) {
    exit 1
}
