package com.vishal.queryTrack.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import com.vishal.queryTrack.dto.response.UserQueryCountResponse;
import com.vishal.queryTrack.models.User;
import com.vishal.queryTrack.models.enums.Department;
import com.vishal.queryTrack.models.enums.UserRole;
import com.vishal.queryTrack.repo.RefreshTokenRepo;
import com.vishal.queryTrack.repo.UserRepo;
import com.vishal.queryTrack.services.impl.AdminServiceImpl;

@ExtendWith(MockitoExtension.class)
class AdminServiceTests {

    @Mock
    private UserRepo userRepo;

    @Mock
    private RefreshTokenRepo refreshTokenRepo;

    @Mock
    private QueryInternalClient queryInternalClient;

    @InjectMocks
    private AdminServiceImpl adminService;

    @Test
    void getAllUserSummaries_enrichesWithQueryCounts() {
        User user = User.builder()
                .id(UUID.randomUUID())
                .username("user")
                .emailId("user@example.com")
                .phoneNumber("1234567890")
                .department(Department.ENGINEERING)
                .role(UserRole.USER)
                .password("encoded")
                .build();

        when(userRepo.findByRole(UserRole.USER, PageRequest.of(0, 10))).thenReturn(new PageImpl<>(List.of(user)));
        when(queryInternalClient.getQueryCounts(List.of(user.getId())))
                .thenReturn(List.of(new UserQueryCountResponse(user.getId(), 3L)));

        var result = adminService.getAllUserSummaries(0, 10);

        assertEquals(1, result.size());
        assertEquals(3L, result.get(0).getNumberOfQueries());
    }

    @Test
    void deleteUser_deletesQueriesThenRefreshTokenThenUser() {
        UUID userId = UUID.randomUUID();
        when(userRepo.existsById(userId)).thenReturn(true);

        String result = adminService.deleteUser(userId);

        assertEquals("User deleted successfully", result);
        verify(queryInternalClient).deleteQueriesByUserId(userId);
        verify(refreshTokenRepo).deleteByUserId(userId);
        verify(userRepo).deleteById(userId);
    }
}
