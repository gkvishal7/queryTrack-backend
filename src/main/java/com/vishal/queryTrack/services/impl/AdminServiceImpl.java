package com.vishal.queryTrack.services.impl;

import com.vishal.queryTrack.dto.request.CategoryRequest;
import com.vishal.queryTrack.dto.response.AdminQueryResponse;
import com.vishal.queryTrack.dto.response.AdminQuerySummary;
import com.vishal.queryTrack.dto.response.AdminQuerySummaryResponse;
import com.vishal.queryTrack.dto.response.AdminUserSummaryResponse;
import com.vishal.queryTrack.dto.response.CategoryResponse;
import com.vishal.queryTrack.dto.response.QueryStats;
import com.vishal.queryTrack.exceptions.AuthException;
import com.vishal.queryTrack.mapper.CategoryMapper;
import com.vishal.queryTrack.mapper.QueryMapper;
import com.vishal.queryTrack.mapper.UserMapper;
import com.vishal.queryTrack.models.Category;
import com.vishal.queryTrack.models.Query;
import com.vishal.queryTrack.models.User;
import com.vishal.queryTrack.models.enums.QueryStatus;
import com.vishal.queryTrack.models.enums.UserRole;
import com.vishal.queryTrack.repo.CategoryRepo;
import com.vishal.queryTrack.repo.QueryRepo;
import com.vishal.queryTrack.repo.UserRepo;
import com.vishal.queryTrack.services.AdminService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class AdminServiceImpl implements AdminService {

    private static final Logger logger = LoggerFactory.getLogger(AdminServiceImpl.class);
    private final UserRepo userRepo;
    private final QueryRepo queryRepo;
    private final CategoryRepo categoryRepo;

    public AdminServiceImpl(UserRepo userRepo, QueryRepo queryRepo, CategoryRepo categoryRepo) {
        this.userRepo = userRepo;
        this.queryRepo = queryRepo;
        this.categoryRepo = categoryRepo;
    }

    @Override
    public List<AdminUserSummaryResponse> getAllUserSummaries(int page, int size) {
        logger.info("Fetching paginated user summaries for admin view. Page: {}, Size: {}", page, size);
        Pageable pageable = PageRequest.of(page, size);
        Page<User> userPage = userRepo.findByRole(UserRole.USER, pageable);
        List<User> users = userPage.getContent();
        if (users.isEmpty()) {
            logger.warn("No users found with role USER.");
            return Collections.emptyList();
        }
        return users.stream()
                .map(user -> {
                    long numberOfQueries = queryRepo.countByUser(user);
                    return UserMapper.toAdminUserSummaryResponse(user, numberOfQueries);
                })
                .collect(Collectors.toList());
    }

    @Override
    public AdminQuerySummaryResponse getAllQuerySummaries(int page, int size){
        logger.info("Fetching paginated query summaries for admin view. Page: {}, Size: {}", page, size);
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "queryIssueDate"));
        Page<Query> queryPage = queryRepo.findAll(pageable);

        long openQueries = queryRepo.countByStatus(QueryStatus.OPEN);
        long inProgressQueries = queryRepo.countByStatus(QueryStatus.IN_PROGRESS);
        long closedQueries = queryRepo.countByStatus(QueryStatus.RESOLVED);

        List<AdminQuerySummary> queries = queryPage.getContent().stream()
                        .map(QueryMapper:: toAdminQuerySummary)
                        .collect(Collectors.toList());

        logger.info("Successfully fetched {} query summaries.", queries.size());
 
        return QueryMapper.toAdminQuerySummaryResponse(queries, new QueryStats(openQueries, inProgressQueries, closedQueries));
    }

    @Override
    public AdminQueryResponse getQueryById(UUID queryId){
        logger.info("Fetching query by ID: {}", queryId);
        Query query = queryRepo.findById(queryId)
                .orElseThrow(() -> {
                    logger.warn("Query not found with ID: {}", queryId);
                    return new IllegalArgumentException("Query not found");
                });
        logger.info("Successfully fetched query with ID: {}", queryId);
        return QueryMapper.toAdminQueryResponse(query);
    }

    @Override
    public String deleteUser(UUID id) {
        logger.info("Processing delete user for ID: {}", id);
        User user = userRepo.findById(id).orElseThrow(() -> new AuthException.UserNotFoundException("User not found"));
        userRepo.delete(user);
        logger.info("User deleted successfully for ID: {}", id);
        return "User deleted successfully";
    }

    @Override
    public List<CategoryResponse> getAllCategories() {
        logger.info("Attempting to fetch all categories.");
        List<CategoryResponse> categories = categoryRepo.findAll()
                .stream()
                .map(category -> {
                    long queryCount = queryRepo.countByCategory(category);
                    return CategoryMapper.toCategoryResponse(category, queryCount); 
                })
                .collect(Collectors.toList());
        logger.info("Successfully fetched {} categories.", categories.size());
        return categories;
    }

    @Override
    public CategoryResponse getCategoryById(UUID id) {
        logger.info("Attempting to fetch category with ID: {}", id);
        Category category = categoryRepo.findById(id)
                .orElseThrow(() -> {
                    logger.warn("Category not found with ID: {}", id);
                    return new IllegalArgumentException("Category not found");
                });
        logger.info("Successfully fetched category with ID: {}", id);
        return CategoryMapper.toCategoryResponse(category, queryRepo.countByCategory(category));
    }

    @Override
    public CategoryResponse addCategory(CategoryRequest request) {
        logger.info("Attempting to add new category with name: {}", request.getName());
        if (categoryRepo.findByName(request.getName()).isPresent()) {
            logger.warn("Category with name {} already exists.", request.getName());
            throw new IllegalArgumentException("Category with this name already exists");
        }
        Category category = CategoryMapper.toCategory(request);
        Category savedCategory = categoryRepo.save(category);
        logger.info("Successfully added category with ID: {}", savedCategory.getId());
        return CategoryMapper.toCategoryResponse(savedCategory, 0);
    }

    @Override
    public CategoryResponse updateCategory(UUID id, CategoryRequest request) {
        logger.info("Attempting to update category with ID: {}", id);
        Category category = categoryRepo.findById(id)
                .orElseThrow(() -> {
                    logger.warn("Category not found with ID: {}", id);
                    return new IllegalArgumentException("Category not found");
                });

        if (!request.getName().equalsIgnoreCase(category.getName())) {
            if (categoryRepo.findByName(request.getName()).isPresent()) {
                logger.warn("Cannot update category ID {}: Name {} already exists.", id, request.getName());
                throw new IllegalArgumentException("Category with this name already exists");
            }
        }

        CategoryMapper.updateCategoryFromRequest(request, category);
        Category updatedCategory = categoryRepo.save(category);
        logger.info("Successfully updated category with ID: {}", updatedCategory.getId());
        return CategoryMapper.toCategoryResponse(updatedCategory, queryRepo.countByCategory(updatedCategory));
    }

    @Override
    public void deleteCategory(UUID id) {
        logger.info("Attempting to delete category with ID: {}", id);
        if (!categoryRepo.existsById(id)) {
            logger.warn("Category not found for deletion with ID: {}", id);
            throw new IllegalArgumentException("Category not found");
        }
        categoryRepo.deleteById(id);
        logger.info("Successfully deleted category with ID: {}", id);
    }
}
