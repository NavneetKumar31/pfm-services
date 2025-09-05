package com.pfm.controllers;

import com.pfm.dtos.ApiResponse;
import com.pfm.dtos.ResponseBuilder;
import com.pfm.models.Category;
import com.pfm.services.CategoryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/pfm/api/v1/categories")
@CrossOrigin(origins = "*") // For development - restrict in production
public class CategoryController {

    private static final Logger logger = LoggerFactory.getLogger(CategoryController.class);
    private final CategoryService categoryService;

    @Autowired
    public CategoryController(CategoryService service) {
        this.categoryService = service;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Category>>> getCategories() {
        logger.info("[GET] Get request to fetch all categories.");
        return ResponseEntity.ok(
                ResponseBuilder.success(
                        categoryService.getAllCategories(),
                        "[Success] Fetched all categories."
                )
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Category>> getCategoryForId(@PathVariable String id) {
        logger.info("[GET] Get request to fetch category with ID -> {}", id);
        return ResponseEntity.ok(
                ResponseBuilder.success(
                        categoryService.getCategoryById(id).orElse(null),
                        "[Success] Fetched category with ID -> " + id
                )
        );
    }

    @GetMapping("/byTxnType/{txnType}")
    public ResponseEntity<ApiResponse<List<Category>>> getCategoriesForTxnType(@PathVariable String txnType) {
        logger.info("[GET] Get request to fetch category with txnType -> {}", txnType);
        return ResponseEntity.ok(
                ResponseBuilder.success(
                        categoryService.getCategoriesByTxnType(txnType),
                        "[Success] Fetched category with txnType -> " + txnType
                )
        );
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Category>> addCategory(@RequestBody Category category) {
        logger.info("[POST] Get request to add category with title -> {}", category.getTitle());
        return ResponseEntity.ok(
                ResponseBuilder.success(
                        categoryService.createCategory(category),
                        "[Success] Added category with title -> " + category.getTitle()
                )
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Category>> updateCategory(@PathVariable String id, @RequestBody Category updated) {
        logger.info("[PUT] Get request to update category with ID -> {}", id);
        return ResponseEntity.ok(
                ResponseBuilder.success(
                        categoryService.updateCategoryById(id, updated),
                        "[Success] Updated category with ID -> " + id
                )
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Category>> deleteCategoryById(@PathVariable String id) {
        logger.info("[DELETE] Get request to delete category with ID -> {}", id);

        categoryService.deleteCategoryById(id);
        return ResponseEntity.ok(
                ResponseBuilder.success(
                        null,
                        "[Success] Deleted category with ID -> " + id
                )
        );
    }
}
