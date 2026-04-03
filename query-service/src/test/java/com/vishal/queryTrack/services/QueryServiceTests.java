package com.vishal.queryTrack.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import com.vishal.queryTrack.dto.request.QueryRequest;
import com.vishal.queryTrack.models.Category;
import com.vishal.queryTrack.models.Query;
import com.vishal.queryTrack.models.enums.Priority;
import com.vishal.queryTrack.models.enums.QueryStatus;
import com.vishal.queryTrack.models.enums.UserRole;
import com.vishal.queryTrack.repo.CategoryRepo;
import com.vishal.queryTrack.repo.QueryRepo;
import com.vishal.queryTrack.security.UserPrincipal;
import com.vishal.queryTrack.services.impl.QueryServiceImpl;

@ExtendWith(MockitoExtension.class)
class QueryServiceTests {

    @Mock
    private QueryRepo queryRepo;

    @Mock
    private CategoryRepo categoryRepo;

    private QueryServiceImpl queryService;
    private Clock fixedClock;
    private UserPrincipal currentUser;
    private Category category;
    private Query query;

    @BeforeEach
    void setUp() {
        fixedClock = Clock.fixed(Instant.parse("2026-04-04T10:15:30Z"), ZoneId.of("Asia/Kolkata"));
        queryService = new QueryServiceImpl(queryRepo, categoryRepo, fixedClock);
        currentUser = new UserPrincipal(UUID.randomUUID(), "user@example.com", "user", UserRole.USER);
        category = Category.builder()
                .id(UUID.randomUUID())
                .name("General")
                .icon("icon")
                .description("desc")
                .createdAt(LocalDateTime.now(fixedClock))
                .updatedAt(LocalDateTime.now(fixedClock))
                .build();
        query = Query.builder()
                .id(UUID.randomUUID())
                .title("Test")
                .description("Description")
                .status(QueryStatus.OPEN)
                .priority(Priority.HIGH)
                .category(category)
                .createdBy(currentUser.getId())
                .createdByEmail(currentUser.getEmailId())
                .queryIssueDate(LocalDateTime.now(fixedClock))
                .updatedAt(LocalDateTime.now(fixedClock))
                .build();
    }

    @Test
    void addQuery_usesCurrentUserIdentity() {
        QueryRequest request = new QueryRequest("Title", "Description", null, "General", "HIGH");
        when(categoryRepo.findByName("General")).thenReturn(Optional.of(category));
        when(queryRepo.save(any(Query.class))).thenReturn(query);

        var response = queryService.addQuery(request, currentUser);

        assertEquals(currentUser.getEmailId(), response.getEmailId());
        verify(queryRepo).save(any(Query.class));
    }

    @Test
    void addQuery_usesConfiguredClockForTimestamps() {
        QueryRequest request = new QueryRequest("Title", "Description", null, "General", "HIGH");
        LocalDateTime expectedNow = LocalDateTime.ofInstant(fixedClock.instant(), fixedClock.getZone());
        when(categoryRepo.findByName("General")).thenReturn(Optional.of(category));
        when(queryRepo.save(any(Query.class))).thenAnswer(invocation -> invocation.getArgument(0));

        queryService.addQuery(request, currentUser);

        verify(queryRepo).save(argThat(savedQuery ->
                expectedNow.equals(savedQuery.getQueryIssueDate())
                        && expectedNow.equals(savedQuery.getUpdatedAt())
                        && currentUser.getId().equals(savedQuery.getCreatedBy())
                        && currentUser.getEmailId().equals(savedQuery.getCreatedByEmail())));
    }

    @Test
    void updateQuery_forbidsDifferentOwner() {
        UserPrincipal anotherUser = new UserPrincipal(UUID.randomUUID(), "other@example.com", "other", UserRole.USER);
        QueryRequest request = new QueryRequest("Title", "Description", QueryStatus.OPEN.name(), "General", "HIGH");
        when(queryRepo.findById(query.getId())).thenReturn(Optional.of(query));

        assertThrows(ResponseStatusException.class, () -> queryService.updateQuery(request, query.getId(), anotherUser));
    }

    @Test
    void updateQuery_usesConfiguredClockForUpdatedAt() {
        QueryRequest request = new QueryRequest("Updated", "Description", QueryStatus.IN_PROGRESS.name(), "General", "HIGH");
        LocalDateTime expectedNow = LocalDateTime.ofInstant(fixedClock.instant(), fixedClock.getZone());
        when(queryRepo.findById(query.getId())).thenReturn(Optional.of(query));
        when(categoryRepo.findByName("General")).thenReturn(Optional.of(category));
        when(queryRepo.save(any(Query.class))).thenAnswer(invocation -> invocation.getArgument(0));

        queryService.updateQuery(request, query.getId(), currentUser);

        assertEquals(expectedNow, query.getUpdatedAt());
    }
}
