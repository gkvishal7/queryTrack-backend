package com.vishal.queryTrack.services.impl;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vishal.queryTrack.dto.response.AdminUserSummaryResponse;
import com.vishal.queryTrack.dto.response.InternalUserSummaryResponse;
import com.vishal.queryTrack.dto.response.UserQueryCountResponse;
import com.vishal.queryTrack.exceptions.AuthException;
import com.vishal.queryTrack.mapper.UserMapper;
import com.vishal.queryTrack.models.User;
import com.vishal.queryTrack.models.enums.UserRole;
import com.vishal.queryTrack.repo.RefreshTokenRepo;
import com.vishal.queryTrack.repo.UserRepo;
import com.vishal.queryTrack.services.AdminService;
import com.vishal.queryTrack.services.QueryInternalClient;

@Service
public class AdminServiceImpl implements AdminService {

    private static final Logger logger = LoggerFactory.getLogger(AdminServiceImpl.class);

    private final UserRepo userRepo;
    private final RefreshTokenRepo refreshTokenRepo;
    private final QueryInternalClient queryInternalClient;

    public AdminServiceImpl(UserRepo userRepo, RefreshTokenRepo refreshTokenRepo, QueryInternalClient queryInternalClient) {
        this.userRepo = userRepo;
        this.refreshTokenRepo = refreshTokenRepo;
        this.queryInternalClient = queryInternalClient;
    }

    @Override
    public List<AdminUserSummaryResponse> getAllUserSummaries(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<User> userPage = userRepo.findByRole(UserRole.USER, pageable);
        List<User> users = userPage.getContent();

        if (users.isEmpty()) {
            return Collections.emptyList();
        }

        Map<UUID, Long> countsByUserId = queryInternalClient.getQueryCounts(users.stream().map(User::getId).toList())
                .stream()
                .collect(Collectors.toMap(UserQueryCountResponse::getUserId, UserQueryCountResponse::getQueryCount));

        return users.stream()
                .map(user -> UserMapper.toAdminUserSummaryResponse(user, countsByUserId.getOrDefault(user.getId(), 0L)))
                .toList();
    }

    @Override
    @Transactional
    public String deleteUser(UUID userId) {
        logger.info("Deleting user {} and orchestrating query cleanup", userId);
        if (!userRepo.existsById(userId)) {
            throw new AuthException.UserNotFoundException("User not found");
        }

        queryInternalClient.deleteQueriesByUserId(userId);
        refreshTokenRepo.deleteByUserId(userId);
        userRepo.deleteById(userId);
        return "User deleted successfully";
    }

    @Override
    public List<InternalUserSummaryResponse> getUserSummaries(List<UUID> userIds) {
        return userRepo.findAllById(userIds)
                .stream()
                .collect(Collectors.toMap(User::getId, Function.identity(), (left, right) -> left))
                .values()
                .stream()
                .map(user -> InternalUserSummaryResponse.builder()
                        .userId(user.getId())
                        .username(user.getUsername())
                        .emailId(user.getEmailId())
                        .department(user.getDepartment())
                        .build())
                .toList();
    }
}
