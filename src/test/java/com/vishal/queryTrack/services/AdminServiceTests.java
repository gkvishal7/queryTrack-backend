package com.vishal.queryTrack.services;

import com.vishal.queryTrack.dto.request.CategoryRequest;
import com.vishal.queryTrack.dto.response.AdminUserSummaryResponse;
import com.vishal.queryTrack.dto.response.CategoryResponse;
import com.vishal.queryTrack.models.Category;
import com.vishal.queryTrack.models.User;
import com.vishal.queryTrack.models.enums.Department;
import com.vishal.queryTrack.models.enums.UserRole;
import com.vishal.queryTrack.repo.CategoryRepo;
import com.vishal.queryTrack.repo.QueryRepo;
import com.vishal.queryTrack.repo.UserRepo;
import com.vishal.queryTrack.services.impl.AdminServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AdminServiceTests {

    @Mock
    private UserRepo userRepo;

    @Mock
    private QueryRepo queryRepo;

    @Mock
    private CategoryRepo categoryRepo;

    @InjectMocks
    private AdminServiceImpl adminService;

    private User user;
    private Category category;
    private CategoryRequest categoryRequest;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(UUID.randomUUID());
        user.setEmailId("test@example.com");
        user.setRole(UserRole.USER);
        user.setDepartment(Department.HR);
        user.setPhoneNumber("1234567890");
        user.setUsername("testuser");

        category = new Category();
        category.setId(UUID.randomUUID());
        category.setName("Test Category");
        category.setIcon("test-icon");
        category.setDescription("test-description");

        categoryRequest = new CategoryRequest("New Category", "new-icon", "Sample Description as follows");
    }

    @Test
    void getAllUserSummaries_returnsListOfSummaries() {
        int page = 0, size = 10;
        Pageable pageable = PageRequest.of(page, size);
        Page<User> userpage = new org.springframework.data.domain.PageImpl<>(Arrays.asList(user), pageable, 1);
 
        when(userRepo.findByRole(UserRole.USER, pageable)).thenReturn(userpage);
        when(queryRepo.countByUser(any(User.class))).thenReturn(5L);

        List<AdminUserSummaryResponse> result = adminService.getAllUserSummaries(page, size);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("test@example.com", result.get(0).getEmailId());
        assertEquals(5L, result.get(0).getNumberOfQueries());
        verify(userRepo, times(1)).findByRole(UserRole.USER, pageable);
        verify(queryRepo, times(1)).countByUser(user);
    }

    @Test
    void getAllCategories_returnsListOfCategories() {
        when(categoryRepo.findAll()).thenReturn(Arrays.asList(category));
        when(queryRepo.countByCategory(any(Category.class))).thenReturn(5L);

        List<CategoryResponse> result = adminService.getAllCategories();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Test Category", result.get(0).getCategoryName());
        assertEquals(5L, result.get(0).getQueryCount());
        verify(categoryRepo, times(1)).findAll();
    }

    @Test
    void getCategoryById_returnsCategory_whenFound() {
        when(categoryRepo.findById(category.getId())).thenReturn(Optional.of(category));

        CategoryResponse result = adminService.getCategoryById(category.getId());

        assertNotNull(result);
        assertEquals("Test Category", result.getCategoryName());
        verify(categoryRepo, times(1)).findById(category.getId());
    }

    @Test
    void getCategoryById_throwsException_whenNotFound() {
        when(categoryRepo.findById(any(UUID.class))).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> adminService.getCategoryById(UUID.randomUUID()));
        verify(categoryRepo, times(1)).findById(any(UUID.class));
    }

    @Test
    void addCategory_success() {
        when(categoryRepo.findByName(categoryRequest.getName())).thenReturn(Optional.empty());
        when(categoryRepo.save(any(Category.class))).thenAnswer(invocation -> {
            Category c = invocation.getArgument(0);
            c.setId(UUID.randomUUID());
            return c;
        });

        CategoryResponse result = adminService.addCategory(categoryRequest);

        assertNotNull(result);
        assertEquals("New Category", result.getCategoryName());
        verify(categoryRepo, times(1)).findByName(categoryRequest.getName());
        verify(categoryRepo, times(1)).save(any(Category.class));
    }

    @Test
    void addCategory_throwsException_whenNameExists() {
        when(categoryRepo.findByName(categoryRequest.getName())).thenReturn(Optional.of(category));

        assertThrows(IllegalArgumentException.class, () -> adminService.addCategory(categoryRequest));
        verify(categoryRepo, times(1)).findByName(categoryRequest.getName());
        verify(categoryRepo, never()).save(any(Category.class));
    }

    @Test
    void updateCategory_success() {
        CategoryRequest updateRequest = new CategoryRequest("Updated Category", "updated-icon", "Updated Description");
        when(categoryRepo.findById(category.getId())).thenReturn(Optional.of(category));
        when(categoryRepo.findByName(updateRequest.getName())).thenReturn(Optional.empty());
        when(categoryRepo.save(any(Category.class))).thenAnswer(invocation -> invocation.getArgument(0));

        CategoryResponse result = adminService.updateCategory(category.getId(), updateRequest);

        assertNotNull(result);
        assertEquals("Updated Category", result.getCategoryName());
        verify(categoryRepo, times(1)).findById(category.getId());
        verify(categoryRepo, times(1)).findByName(updateRequest.getName());
        verify(categoryRepo, times(1)).save(any(Category.class));
    }

    @Test
    void updateCategory_throwsException_whenNotFound() {
        when(categoryRepo.findById(any(UUID.class))).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> adminService.updateCategory(UUID.randomUUID(), categoryRequest));
        verify(categoryRepo, times(1)).findById(any(UUID.class));
        verify(categoryRepo, never()).save(any(Category.class));
    }

    @Test
    void updateCategory_throwsException_whenNewNameExists() {
        Category existingCategoryWithNewName = new Category();
        existingCategoryWithNewName.setId(UUID.randomUUID());
        existingCategoryWithNewName.setName("Existing Category");

        CategoryRequest updateRequest = new CategoryRequest("Existing Category", "updated-icon", "Updated Description");

        when(categoryRepo.findById(category.getId())).thenReturn(Optional.of(category));
        when(categoryRepo.findByName(updateRequest.getName())).thenReturn(Optional.of(existingCategoryWithNewName));

        assertThrows(IllegalArgumentException.class, () -> adminService.updateCategory(category.getId(), updateRequest));
        verify(categoryRepo, times(1)).findById(category.getId());
        verify(categoryRepo, times(1)).findByName(updateRequest.getName());
        verify(categoryRepo, never()).save(any(Category.class));
    }

    @Test
    void deleteCategory_success() {
        when(categoryRepo.existsById(category.getId())).thenReturn(true);
        doNothing().when(categoryRepo).deleteById(category.getId());

        adminService.deleteCategory(category.getId());

        verify(categoryRepo, times(1)).existsById(category.getId());
        verify(categoryRepo, times(1)).deleteById(category.getId());
    }

    @Test
    void deleteCategory_throwsException_whenNotFound() {
        when(categoryRepo.existsById(any(UUID.class))).thenReturn(false);

        assertThrows(IllegalArgumentException.class, () -> adminService.deleteCategory(UUID.randomUUID()));
        verify(categoryRepo, times(1)).existsById(any(UUID.class));
        verify(categoryRepo, never()).deleteById(any(UUID.class));
    }
}