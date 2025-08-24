package com.vishal.queryTrack.services;

import com.vishal.queryTrack.dto.request.QueryRequest;
import com.vishal.queryTrack.dto.response.CategoryResponse;
import com.vishal.queryTrack.dto.response.QueryResponse;
import com.vishal.queryTrack.dto.response.QuerySummaryResponse;
import com.vishal.queryTrack.models.Category;
import com.vishal.queryTrack.models.Query;
import com.vishal.queryTrack.models.User;
import com.vishal.queryTrack.models.enums.Priority;
import com.vishal.queryTrack.models.enums.QueryStatus;
import com.vishal.queryTrack.models.enums.UserRole;
import com.vishal.queryTrack.repo.CategoryRepo;
import com.vishal.queryTrack.repo.QueryRepo;
import com.vishal.queryTrack.repo.UserRepo;
import com.vishal.queryTrack.services.impl.QueryServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class QueryServiceTests {

    @Mock
    private QueryRepo queryRepo;

    @Mock
    private UserRepo userRepo;

    @Mock
    private CategoryRepo categoryRepo;

    @InjectMocks
    private QueryServiceImpl queryService;

    private User user;
    private Category category;
    private Query query;
    private QueryRequest queryRequest;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(UUID.randomUUID());
        user.setEmailId("test@example.com");
        user.setRole(UserRole.USER);

        category = new Category();
        category.setId(UUID.randomUUID());
        category.setName("Software");
        category.setIcon("📋");
        category.setDescription("Software related issues");

        query = new Query();
        query.setId(UUID.randomUUID());
        query.setTitle("Test Query");
        query.setDescription("Test Description");
        query.setUser(user);
        query.setCategory(category);
        query.setPriority(Priority.MEDIUM);
        query.setStatus(QueryStatus.OPEN);
        query.setQueryIssueDate(LocalDateTime.now());

        queryRequest = new QueryRequest("New Title", "New Description", QueryStatus.OPEN.name(), "Software", Priority.LOW.name());
    }

    @Test
    void getQueries_shouldReturnListOfQuerySummaries() {

        Mockito.when(userRepo.findById(user.getId())).thenReturn(Optional.of(user));
        Mockito.when(queryRepo.countByStatusAndUser(any(QueryStatus.class), eq(user))).thenReturn(5L);
        int page = 0, size = 10;
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "queryIssueDate"));
        Page<Query> queryPage = new PageImpl<>(List.of(query, query, query));
        Mockito.when(queryRepo.findByUser(user, pageable)).thenReturn(queryPage);

        // Act
        QuerySummaryResponse result = queryService.getQueries(page, size, user.getId());

        // Assert
        assertNotNull(result);
        assertEquals(3, result.getQueries().size());
        Mockito.verify(queryRepo).findByUser(user, pageable);
        assertEquals("Test Query", result.getQueries().get(0).getTitle());
        assertEquals(result.getQueryStats().getOpenQueries(), 5);
        verify(queryRepo, atMostOnce()).findAll(pageable);

    }

    @Test
    void getQueries_shouldReturnListOfQueryCategories() {

        Mockito.when(categoryRepo.findAll(Sort.by(Sort.Direction.ASC, "name"))).thenReturn(List.of(category));

        // Act
        List<CategoryResponse> result = queryService.getCategories();

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Software", result.get(0).getCategoryName());
        verify(categoryRepo, atMostOnce()).findAll(Sort.by(Sort.Direction.ASC, "name"));
    }

    @Test
    void getQueryById_returnsQuery_whenFound() {
        when(userRepo.findById(user.getId())).thenReturn(Optional.of(user));
        when(queryRepo.findById(query.getId())).thenReturn(Optional.of(query));

        QueryResponse result = queryService.getQueryById(query.getId(), user.getId());

        assertNotNull(result);
        assertEquals("Test Query", result.getTitle());
        verify(queryRepo, times(1)).findById(query.getId());
    }

    @Test
    void getQueryById_throwsException_whenNotFound() {
        when(userRepo.findById(user.getId())).thenReturn(Optional.of(user));
        when(queryRepo.findById(any(UUID.class))).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> queryService.getQueryById(UUID.randomUUID(), user.getId()));
        verify(queryRepo, times(1)).findById(any(UUID.class));
    }

    @Test
    void addQuery_success() {
        when(userRepo.findById(user.getId())).thenReturn(Optional.of(user));
        when(categoryRepo.findByName(queryRequest.getCategoryName())).thenReturn(Optional.of(category));
        when(queryRepo.save(any(Query.class))).thenReturn(query);

        QueryResponse result = queryService.addQuery(queryRequest, user.getId());

        assertNotNull(result);
        assertEquals("Test Query", result.getTitle());
        verify(userRepo, times(1)).findById(user.getId());
        verify(categoryRepo, times(1)).findByName(queryRequest.getCategoryName());
        verify(queryRepo, times(1)).save(any(Query.class));
    }

    @Test
    void addQuery_throwsException_whenUserNotFound() {
        when(userRepo.findById(any(UUID.class))).thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class, () -> queryService.addQuery(queryRequest, UUID.randomUUID()));
        verify(userRepo, times(1)).findById(any(UUID.class));
        verify(categoryRepo, never()).findByName(anyString());
        verify(queryRepo, never()).save(any(Query.class));
    }

    @Test
    void addQuery_throwsException_whenCategoryNotFound() {
        when(userRepo.findById(user.getId())).thenReturn(Optional.of(user));
        when(categoryRepo.findByName(anyString())).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> queryService.addQuery(queryRequest, user.getId()));
        verify(userRepo, times(1)).findById(user.getId());
        verify(categoryRepo, times(1)).findByName(anyString());
        verify(queryRepo, never()).save(any(Query.class));
    }

    @Test
    void updateQuery_success() {
        when(queryRepo.findById(query.getId())).thenReturn(Optional.of(query));
        when(userRepo.findById(user.getId())).thenReturn(Optional.of(user));
        when(categoryRepo.findByName(queryRequest.getCategoryName())).thenReturn(Optional.of(category));
        when(queryRepo.save(any(Query.class))).thenAnswer(i -> i.getArguments()[0]);

        QueryResponse result = queryService.updateQuery(queryRequest, query.getId(), user.getId());

        assertNotNull(result);
        assertEquals("New Title", result.getTitle());
        assertEquals("New Description", result.getDescription());
        assertEquals(QueryStatus.OPEN, result.getStatus());
        assertEquals(Priority.LOW, result.getPriority());
        verify(queryRepo, times(1)).findById(query.getId());
        verify(userRepo, times(1)).findById(user.getId());
        verify(categoryRepo, times(1)).findByName(queryRequest.getCategoryName());
        verify(queryRepo, times(1)).save(any(Query.class));
    }

    @Test
    void updateQuery_throwsException_whenQueryNotFound() {
        when(queryRepo.findById(any(UUID.class))).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> queryService.updateQuery(queryRequest, UUID.randomUUID(), user.getId()));
        verify(queryRepo, times(1)).findById(any(UUID.class));
        verify(userRepo, never()).findById(any(UUID.class));
        verify(categoryRepo, never()).findByName(anyString());
        verify(queryRepo, never()).save(any(Query.class));
    }

    @Test
    void updateQuery_throwsException_whenUserNotFound() {
        when(queryRepo.findById(query.getId())).thenReturn(Optional.of(query));
        when(userRepo.findById(any(UUID.class))).thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class, () -> queryService.updateQuery(queryRequest, query.getId(), UUID.randomUUID()));
        verify(queryRepo, times(1)).findById(query.getId());
        verify(userRepo, times(1)).findById(any(UUID.class));
        verify(categoryRepo, never()).findByName(anyString());
        verify(queryRepo, never()).save(any(Query.class));
    }

    @Test
    void updateQuery_throwsException_whenUnauthorized() {
        User anotherUser = new User();
        anotherUser.setId(UUID.randomUUID());
        anotherUser.setRole(UserRole.USER);

        when(queryRepo.findById(query.getId())).thenReturn(Optional.of(query));
        when(userRepo.findById(anotherUser.getId())).thenReturn(Optional.of(anotherUser));

        assertThrows(ResponseStatusException.class, () -> queryService.updateQuery(queryRequest, query.getId(), anotherUser.getId()));
        verify(queryRepo, times(1)).findById(query.getId());
        verify(userRepo, times(1)).findById(anotherUser.getId());
        verify(categoryRepo, never()).findByName(anyString());
        verify(queryRepo, never()).save(any(Query.class));
    }

    @Test
    void deleteQuery_success() {
        when(queryRepo.findById(query.getId())).thenReturn(Optional.of(query));
        when(userRepo.findById(user.getId())).thenReturn(Optional.of(user));
        doNothing().when(queryRepo).deleteById(query.getId());

        queryService.deleteQuery(query.getId(), user.getId());

        verify(queryRepo, times(1)).findById(query.getId());
        verify(userRepo, times(1)).findById(user.getId());
        verify(queryRepo, times(1)).deleteById(query.getId());
    }

    @Test
    void deleteQuery_throwsException_whenQueryNotFound() {
        when(queryRepo.findById(any(UUID.class))).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> queryService.deleteQuery(UUID.randomUUID(), user.getId()));
        verify(queryRepo, times(1)).findById(any(UUID.class));
        verify(userRepo, never()).findById(any(UUID.class));
        verify(queryRepo, never()).deleteById(any(UUID.class));
    }

    @Test
    void deleteQuery_throwsException_whenUserNotFound() {
        when(queryRepo.findById(query.getId())).thenReturn(Optional.of(query));
        when(userRepo.findById(any(UUID.class))).thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class, () -> queryService.deleteQuery(query.getId(), UUID.randomUUID()));
        verify(queryRepo, times(1)).findById(query.getId());
        verify(userRepo, times(1)).findById(any(UUID.class));
        verify(queryRepo, never()).deleteById(any(UUID.class));
    }

    @Test
    void deleteQuery_throwsException_whenUnauthorized() {
        User anotherUser = new User();
        anotherUser.setId(UUID.randomUUID());
        anotherUser.setRole(UserRole.USER);

        when(queryRepo.findById(query.getId())).thenReturn(Optional.of(query));
        when(userRepo.findById(anotherUser.getId())).thenReturn(Optional.of(anotherUser));

        assertThrows(ResponseStatusException.class, () -> queryService.deleteQuery(query.getId(), anotherUser.getId()));
        verify(queryRepo, times(1)).findById(query.getId());
        verify(userRepo, times(1)).findById(anotherUser.getId());
        verify(queryRepo, never()).deleteById(any(UUID.class));
    }

}