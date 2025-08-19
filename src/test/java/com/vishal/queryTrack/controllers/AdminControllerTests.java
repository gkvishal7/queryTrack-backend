package com.vishal.queryTrack.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.vishal.queryTrack.dto.request.CategoryRequest;
import com.vishal.queryTrack.dto.response.AdminUserSummaryResponse;
import com.vishal.queryTrack.dto.response.CategoryResponse;
import com.vishal.queryTrack.models.enums.Department;
import com.vishal.queryTrack.models.enums.UserRole;
import com.vishal.queryTrack.services.AdminService;
import com.vishal.queryTrack.security.UserPrincipal;
import com.vishal.queryTrack.models.User;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.web.server.ResponseStatusException;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@WebMvcTest(AdminController.class)
@Import(AdminControllerTests.TestSecurityConfig.class)
@ActiveProfiles("test")
public class AdminControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AdminService adminService;

    @Autowired
    private ObjectMapper objectMapper;

    private CategoryRequest categoryRequest;
    private CategoryResponse categoryResponse;
    private UserPrincipal adminUser;
    private UserPrincipal regularUser;

    @TestConfiguration
    @EnableMethodSecurity
    static class TestSecurityConfig {
        @Bean
        public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
            http.csrf(customizer -> customizer.disable())
                .authorizeHttpRequests( request -> request.anyRequest().authenticated()); // Authenticated by default

            return http.build();
        }
    }

    @BeforeEach
    void setUp() {
        categoryRequest = new CategoryRequest("Test Category", "test-icon", "test-description");
        categoryResponse = new CategoryResponse(UUID.randomUUID(), "Test Category", "test-icon", "test-description", 1);

        User admin = new User();
        admin.setId(UUID.randomUUID());
        admin.setEmailId("admin@example.com");
        admin.setPassword("password");
        admin.setRole(UserRole.ADMIN);
        adminUser = new UserPrincipal(admin);

        User user = new User();
        user.setId(UUID.randomUUID());
        user.setEmailId("user@example.com");
        user.setPassword("password");
        user.setRole(UserRole.USER);
        regularUser = new UserPrincipal(user);
    }

    @Test
    void getAllCategories_success_asAdmin() throws Exception {
        List<CategoryResponse> categories = Arrays.asList(categoryResponse, new CategoryResponse(UUID.randomUUID(), "Another Category", "another-icon", "another-description", 1));
        Mockito.when(adminService.getAllCategories()).thenReturn(categories);

        mockMvc.perform(MockMvcRequestBuilders.get("/api/v1/admin/categories").with(user(adminUser)))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.message").value("Categories fetched successfully."))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data[0].categoryName").value("Test Category"));
    }

    @Test
    void getAllCategories_forbidden_asRegularUser() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/api/v1/admin/categories").with(user(regularUser)))
                .andExpect(MockMvcResultMatchers.status().isForbidden());
    }

    @Test
    void getAllCategories_unauthorized_asAnonymous() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/api/v1/admin/categories"))
                .andExpect(MockMvcResultMatchers.status().isForbidden());
    }

    @Test
    void getAllUserSummaries_success_asAdmin() throws Exception {
        int page = 0, size = 1;
        List<AdminUserSummaryResponse> userSummaries = Arrays.asList(new AdminUserSummaryResponse(UUID.randomUUID(), "User One", "user1@example.com", UserRole.USER, Department.HR, "1234567890", 5L));
        Mockito.when(adminService.getAllUserSummaries(page, size)).thenReturn(userSummaries);

        mockMvc.perform(MockMvcRequestBuilders.get("/api/v1/admin/users")
                .param("page", String.valueOf(page))
                .param("size", String.valueOf(size))
                .with(user(adminUser)))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.message").value("User summaries fetched successfully."))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data[0].emailId").value("user1@example.com"));
    }

    @Test
    void getAllUserSummaries_forbidden_asRegularUser() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/api/v1/admin/users").with(user(regularUser)))
                .andExpect(MockMvcResultMatchers.status().isForbidden());
    }

    @Test
    void getAllUserSummaries_unauthorized_asAnonymous() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/api/v1/admin/users"))
                .andExpect(MockMvcResultMatchers.status().isForbidden());
    }

    @Test
    void deleteUserTest_success() throws Exception {
        
        Mockito.when(adminService.deleteUser(Mockito.any(UUID.class)))
            .thenReturn("User deleted successfully");
            
        mockMvc.perform(MockMvcRequestBuilders.delete("/api/v1/admin/users/{userId}", UUID.randomUUID()).with(user(adminUser)))
            .andExpect(MockMvcResultMatchers.status().isOk())
            .andExpect(MockMvcResultMatchers.jsonPath("$.message").value("User deleted successfully"));
    }

    @Test
    void deleteUserTest_unauthorized() throws Exception {

        Mockito.when(adminService.deleteUser(Mockito.any(UUID.class)))
            .thenThrow(new ResponseStatusException(HttpStatus.FORBIDDEN, "Access Denied: You do not have the necessary permissions."));

        mockMvc.perform(MockMvcRequestBuilders.delete("/api/v1/admin/users/{userId}", UUID.randomUUID()).with(user(regularUser)))
            .andExpect(MockMvcResultMatchers.status().isForbidden())
            .andExpect(MockMvcResultMatchers.jsonPath("$.message").value("Access Denied: You do not have the necessary permissions."));
    }

    @Test
    void getCategoryById_success_asAdmin() throws Exception {
        Mockito.when(adminService.getCategoryById(categoryResponse.getId())).thenReturn(categoryResponse);

        mockMvc.perform(MockMvcRequestBuilders.get("/api/v1/admin/categories/{id}", categoryResponse.getId()).with(user(adminUser)))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.message").value("Category fetched successfully."))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.categoryName").value("Test Category"));
    }

    @Test
    void getCategoryById_forbidden_asRegularUser() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/api/v1/admin/categories/{id}", categoryResponse.getId()).with(user(regularUser)))
                .andExpect(MockMvcResultMatchers.status().isForbidden());
    }

    @Test
    void getCategoryById_unauthorized_asAnonymous() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/api/v1/admin/categories/{id}", categoryResponse.getId()))
                .andExpect(MockMvcResultMatchers.status().isForbidden());
    }

    @Test
    void addCategory_success_asAdmin() throws Exception {
        Mockito.when(adminService.addCategory(Mockito.any(CategoryRequest.class))).thenReturn(categoryResponse);

        mockMvc.perform(MockMvcRequestBuilders.post("/api/v1/admin/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(categoryRequest))
                        .with(user(adminUser)))
                .andExpect(MockMvcResultMatchers.status().isCreated())
                .andExpect(MockMvcResultMatchers.jsonPath("$.message").value("Category added successfully."))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.categoryName").value("Test Category"));
    }

    @Test
    void addCategory_forbidden_asRegularUser() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.post("/api/v1/admin/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(categoryRequest))
                        .with(user(regularUser)))
                .andExpect(MockMvcResultMatchers.status().isForbidden());
    }

    @Test
    void addCategory_unauthorized_asAnonymous() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.post("/api/v1/admin/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(categoryRequest)))
                .andExpect(MockMvcResultMatchers.status().isForbidden());
    }

    @Test
    void updateCategory_success_asAdmin() throws Exception {
        CategoryRequest updatedRequest = new CategoryRequest("Updated Category", "updated-icon", "updated-description");
        CategoryResponse updatedResponse = new CategoryResponse(categoryResponse.getId(), "Updated Category", "updated-icon", "updated-description", 1);
        Mockito.when(adminService.updateCategory(Mockito.eq(categoryResponse.getId()), Mockito.any(CategoryRequest.class)))
                .thenReturn(updatedResponse);

        mockMvc.perform(MockMvcRequestBuilders.put("/api/v1/admin/categories/{id}", categoryResponse.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatedRequest))
                        .with(user(adminUser)))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.message").value("Category updated successfully."))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.categoryName").value("Updated Category"));
    }

    @Test
    void updateCategory_forbidden_asRegularUser() throws Exception {
        CategoryRequest updatedRequest = new CategoryRequest("Updated Category", "updated-icon", "updated-description");
        mockMvc.perform(MockMvcRequestBuilders.put("/api/v1/admin/categories/{id}", categoryResponse.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatedRequest))
                        .with(user(regularUser)))
                .andExpect(MockMvcResultMatchers.status().isForbidden());
    }

    @Test
    void updateCategory_unauthorized_asAnonymous() throws Exception {
        CategoryRequest updatedRequest = new CategoryRequest("Updated Category", "updated-icon", "updated-description");
        mockMvc.perform(MockMvcRequestBuilders.put("/api/v1/admin/categories/{id}", categoryResponse.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatedRequest)))
                .andExpect(MockMvcResultMatchers.status().isForbidden());
    }

    @Test
    void deleteCategory_success_asAdmin() throws Exception {
        Mockito.doNothing().when(adminService).deleteCategory(Mockito.any(UUID.class));

        mockMvc.perform(MockMvcRequestBuilders.delete("/api/v1/admin/categories/{id}", categoryResponse.getId()).with(user(adminUser)))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.message").value("Category deleted successfully."));
    }

    @Test
    void deleteCategory_forbidden_asRegularUser() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.delete("/api/v1/admin/categories/{id}", categoryResponse.getId()).with(user(regularUser)))
                .andExpect(MockMvcResultMatchers.status().isForbidden());
    }

    @Test
    void deleteCategory_unauthorized_asAnonymous() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.delete("/api/v1/admin/categories/{id}", categoryResponse.getId()))
                .andExpect(MockMvcResultMatchers.status().isForbidden());
    }

}