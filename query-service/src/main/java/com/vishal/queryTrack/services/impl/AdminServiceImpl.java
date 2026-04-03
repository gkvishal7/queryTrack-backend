package com.vishal.queryTrack.services.impl;

import java.time.Clock;
import java.time.LocalDateTime;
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
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vishal.queryTrack.dto.request.CategoryRequest;
import com.vishal.queryTrack.dto.response.AdminQueryResponse;
import com.vishal.queryTrack.dto.response.AdminQuerySummary;
import com.vishal.queryTrack.dto.response.AdminQuerySummaryResponse;
import com.vishal.queryTrack.dto.response.CategoryResponse;
import com.vishal.queryTrack.dto.response.InternalUserSummaryResponse;
import com.vishal.queryTrack.dto.response.QueryStats;
import com.vishal.queryTrack.dto.response.UserQueryCountResponse;
import com.vishal.queryTrack.mapper.CategoryMapper;
import com.vishal.queryTrack.mapper.QueryMapper;
import com.vishal.queryTrack.models.Category;
import com.vishal.queryTrack.models.Query;
import com.vishal.queryTrack.models.enums.QueryStatus;
import com.vishal.queryTrack.repo.CategoryRepo;
import com.vishal.queryTrack.repo.QueryRepo;
import com.vishal.queryTrack.services.AdminService;
import com.vishal.queryTrack.services.IdentityInternalClient;

@Service
public class AdminServiceImpl implements AdminService {

    private static final Logger logger = LoggerFactory.getLogger(AdminServiceImpl.class);

    private final QueryRepo queryRepo;
    private final CategoryRepo categoryRepo;
    private final IdentityInternalClient identityInternalClient;
    private final Clock clock;

    public AdminServiceImpl(QueryRepo queryRepo, CategoryRepo categoryRepo, IdentityInternalClient identityInternalClient,
            Clock clock) {
        this.queryRepo = queryRepo;
        this.categoryRepo = categoryRepo;
        this.identityInternalClient = identityInternalClient;
        this.clock = clock;
    }

    @Override
    public List<CategoryResponse> getAllCategories() {
        return categoryRepo.findAll().stream()
                .map(category -> CategoryMapper.toCategoryResponse(category, queryRepo.countByCategory(category)))
                .toList();
    }

    @Override
    public CategoryResponse getCategoryById(UUID id) {
        Category category = categoryRepo.findById(id).orElseThrow(() -> new IllegalArgumentException("Category not found"));
        return CategoryMapper.toCategoryResponse(category, queryRepo.countByCategory(category));
    }

    @Override
    public CategoryResponse addCategory(CategoryRequest request) {
        if (categoryRepo.findByName(request.getCategoryName()).isPresent()) {
            throw new IllegalArgumentException("Category with this name already exists");
        }
        Category saved = categoryRepo.save(CategoryMapper.toCategory(request, LocalDateTime.now(clock)));
        return CategoryMapper.toCategoryResponse(saved, 0);
    }

    @Override
    public CategoryResponse updateCategory(UUID id, CategoryRequest request) {
        Category category = categoryRepo.findById(id).orElseThrow(() -> new IllegalArgumentException("Category not found"));
        if (!request.getCategoryName().equalsIgnoreCase(category.getName()) && categoryRepo.findByName(request.getCategoryName()).isPresent()) {
            throw new IllegalArgumentException("Category with this name already exists");
        }
        CategoryMapper.updateCategoryFromRequest(request, category, LocalDateTime.now(clock));
        Category updated = categoryRepo.save(category);
        return CategoryMapper.toCategoryResponse(updated, queryRepo.countByCategory(updated));
    }

    @Override
    public void deleteCategory(UUID id) {
        if (!categoryRepo.existsById(id)) {
            throw new IllegalArgumentException("Category not found");
        }
        categoryRepo.deleteById(id);
    }

    @Override
    public AdminQuerySummaryResponse getAllQuerySummaries(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "queryIssueDate"));
        Page<Query> queryPage = queryRepo.findAll(pageable);

        Map<UUID, InternalUserSummaryResponse> userSummaries = fetchUserSummaryMap(queryPage.getContent());
        List<AdminQuerySummary> queries = queryPage.getContent().stream()
                .map(query -> QueryMapper.toAdminQuerySummary(query, userSummaries.get(query.getCreatedBy())))
                .toList();

        return QueryMapper.toAdminQuerySummaryResponse(
                queries,
                new QueryStats(
                        queryRepo.countByStatus(QueryStatus.OPEN),
                        queryRepo.countByStatus(QueryStatus.IN_PROGRESS),
                        queryRepo.countByStatus(QueryStatus.RESOLVED)));
    }

    @Override
    public AdminQueryResponse getQueryById(UUID queryId) {
        Query query = queryRepo.findById(queryId).orElseThrow(() -> new IllegalArgumentException("Query not found"));
        InternalUserSummaryResponse userSummary = fetchUserSummaryMap(List.of(query)).get(query.getCreatedBy());
        return QueryMapper.toAdminQueryResponse(query, userSummary);
    }

    @Override
    public List<UserQueryCountResponse> getQueryCounts(List<UUID> userIds) {
        if (userIds.isEmpty()) {
            return Collections.emptyList();
        }
        Map<UUID, Long> countsByUserId = queryRepo.findByCreatedByIn(userIds)
                .stream()
                .collect(Collectors.groupingBy(Query::getCreatedBy, Collectors.counting()));

        return userIds.stream()
                .map(userId -> UserQueryCountResponse.builder().userId(userId).queryCount(countsByUserId.getOrDefault(userId, 0L)).build())
                .toList();
    }

    @Override
    @Transactional
    public long deleteQueriesByUserId(UUID userId) {
        logger.info("Deleting queries for user {}", userId);
        return queryRepo.deleteByCreatedBy(userId);
    }

    private Map<UUID, InternalUserSummaryResponse> fetchUserSummaryMap(List<Query> queries) {
        List<UUID> userIds = queries.stream().map(Query::getCreatedBy).distinct().toList();
        return identityInternalClient.getUserSummaries(userIds)
                .stream()
                .collect(Collectors.toMap(InternalUserSummaryResponse::getUserId, Function.identity()));
    }
}
