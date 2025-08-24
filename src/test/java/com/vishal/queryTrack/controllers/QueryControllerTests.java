package com.vishal.queryTrack.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.vishal.queryTrack.dto.request.QueryRequest;
import com.vishal.queryTrack.dto.response.CategoryResponse;
import com.vishal.queryTrack.dto.response.QueryResponse;
import com.vishal.queryTrack.dto.response.QueryStats;
import com.vishal.queryTrack.dto.response.QuerySummary;
import com.vishal.queryTrack.dto.response.QuerySummaryResponse;
import com.vishal.queryTrack.models.enums.Priority;
import com.vishal.queryTrack.models.enums.QueryStatus;
import com.vishal.queryTrack.models.User;
import com.vishal.queryTrack.models.enums.UserRole;
import com.vishal.queryTrack.security.UserPrincipal;
import com.vishal.queryTrack.services.QueryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;

@WebMvcTest(QueryController.class)
@Import(QueryControllerTests.NoSecurityConfig.class)
@ActiveProfiles("test")
public class QueryControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private QueryService queryService;

    @Autowired
    private ObjectMapper objectMapper;

    private QueryRequest queryRequest;
    private QueryResponse queryResponse;
    private QuerySummaryResponse querySummaryResponse;
    private UserPrincipal currentUser;
    private CategoryResponse categoryResponse;

    @TestConfiguration
    static class NoSecurityConfig {
        @Bean
        public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
            http.csrf(customizer -> customizer.disable())
                .authorizeHttpRequests( request -> request.anyRequest().permitAll());

            return http.build();
        }
    }

    @BeforeEach
    void setUp() {
        UUID userId = UUID.randomUUID();
        UUID queryId = UUID.randomUUID();

        queryRequest = new QueryRequest("Test Title", "Test Description", "Test Category", Priority.HIGH.name(), QueryStatus.OPEN.name());
        queryResponse = new QueryResponse(queryId, "Test Title", "Test Description", QueryStatus.OPEN, "Test Category", Priority.HIGH, LocalDateTime.now(), "user@example.com");
        querySummaryResponse = new QuerySummaryResponse(List.of(new QuerySummary(queryId, "Test Title", QueryStatus.OPEN, "Test Category", Priority.HIGH, LocalDateTime.now(), "user@example.com")), new QueryStats(1, 2, 3));

        categoryResponse = new CategoryResponse(UUID.randomUUID(), "Test Category", "📋",  "Test Description", 0);

        User user = new User();
        user.setId(userId);
        user.setEmailId("user@example.com");
        user.setPassword("password");
        user.setRole(UserRole.USER);
        currentUser = new UserPrincipal(user);
    }

    @Test
    void getQueries_success() throws Exception {
        int page = 0, size = 1;
        Mockito.when(queryService.getQueries(Mockito.eq(page), Mockito.eq(size), Mockito.eq(currentUser.getId()))).thenReturn(querySummaryResponse);

        mockMvc.perform(MockMvcRequestBuilders.get("/api/v1/queries")
            .param("page", String.valueOf(page))
            .param("size", String.valueOf(size))
            .with(user(currentUser)))
            .andExpect(MockMvcResultMatchers.status().isOk())
            .andExpect(MockMvcResultMatchers.jsonPath("$.message").value("Queries retrieved successfully"))
            .andExpect(MockMvcResultMatchers.jsonPath("$.data.queries[0].title").value("Test Title"));
    }

    @Test
    void getCategories_success() throws Exception {
        Mockito.when(queryService.getCategories()).thenReturn(List.of(categoryResponse));

        mockMvc.perform(MockMvcRequestBuilders.get("/api/v1/queries/categories")
            .with(user(currentUser)))
            .andExpect(MockMvcResultMatchers.status().isOk())
            .andExpect(MockMvcResultMatchers.jsonPath("$.message").value("Categories summary retrieved successfully"))
            .andExpect(MockMvcResultMatchers.jsonPath("$.data[0].categoryName").value("Test Category"));
    }

    @Test
    void getQueryById_success() throws Exception {
        Mockito.when(queryService.getQueryById(Mockito.eq(queryResponse.getQueryId()), Mockito.eq(currentUser.getId()))).thenReturn(queryResponse);

        mockMvc.perform(MockMvcRequestBuilders.get("/api/v1/queries/{queryId}", queryResponse.getQueryId()).with(user(currentUser)))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.message").value("Query retrieved successfully"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.title").value("Test Title"));
    }

    @Test
    void addQuery_success() throws Exception {
        Mockito.when(queryService.addQuery(Mockito.any(QueryRequest.class), Mockito.eq(currentUser.getId()))).thenReturn(queryResponse);

        mockMvc.perform(MockMvcRequestBuilders.post("/api/v1/queries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(queryRequest))
                        .with(user(currentUser)))
                .andExpect(MockMvcResultMatchers.status().isCreated())
                .andExpect(MockMvcResultMatchers.jsonPath("$.message").value("Query created successfully"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.title").value("Test Title"));
    }

    @Test
    void updateQuery_success() throws Exception {
        QueryRequest updatedRequest = new QueryRequest("Updated Title", "Updated Description", "Updated Category", Priority.LOW.name(), QueryStatus.RESOLVED.name());
        QueryResponse updatedResponse = new QueryResponse(queryResponse.getQueryId(), "Updated Title", "Updated Description", QueryStatus.RESOLVED, "Updated Category", Priority.LOW, LocalDateTime.now(), "user@example.com");

        Mockito.when(queryService.updateQuery(Mockito.any(QueryRequest.class), Mockito.eq(queryResponse.getQueryId()), Mockito.eq(currentUser.getId())))
                .thenReturn(updatedResponse);

        mockMvc.perform(MockMvcRequestBuilders.put("/api/v1/queries/{queryId}", queryResponse.getQueryId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatedRequest))
                        .with(user(currentUser)))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.message").value("Query updated successfully"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.title").value("Updated Title"));
    }

    @Test
    void deleteQuery_success() throws Exception {
        Mockito.doNothing().when(queryService).deleteQuery(Mockito.any(UUID.class), Mockito.eq(currentUser.getId()));

        mockMvc.perform(MockMvcRequestBuilders.delete("/api/v1/queries/{queryId}", queryResponse.getQueryId())
                        .with(user(currentUser)))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.message").value("Query deleted successfully"));
    }
}