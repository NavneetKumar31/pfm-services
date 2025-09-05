package com.pfm.services.serviceImpls;

import com.pfm.dtos.TransactionResponse;
import com.pfm.exceptions.DbAccessException;
import com.pfm.exceptions.ResourceNotFound;
import com.pfm.models.AuditLog;
import com.pfm.models.Category;
import com.pfm.repositories.CategoryRepository;
import com.pfm.services.CategoryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CategoryServiceImpl implements CategoryService {

    private static final Logger logger = LoggerFactory.getLogger(CategoryServiceImpl.class);
    private final CategoryRepository categoryRepository;

    @Autowired
    public CategoryServiceImpl(CategoryRepository repository) {
        this.categoryRepository = repository;
    }

    @Override
    public List<Category> getAllCategories() {
        logger.info("Fetching all categories from DB.");

        try {
            return categoryRepository.findAll();
        } catch (DataAccessException ex) {
            logger.error("Unable to fetch all categories", ex);
            throw new DbAccessException("Unable to fetch all categories", ex);
        }
    }

    @Override
    public Optional<Category> getCategoryById(String id) {
        logger.info("Fetching category with ID -> {}", id);

        try {
            return categoryRepository.findById(id);
        } catch (DataAccessException ex) {
            logger.error("Unable to fetch all categories", ex);
            throw new DbAccessException("Unable to fetch all categories", ex);
        }
    }

    @Override
    public List<Category> getCategoriesByTxnType(String txnType) {
        logger.info("Fetching categories with txnType -> {}", txnType);

        try {
            return categoryRepository.findByTxnType(txnType);
        } catch (DataAccessException ex) {
            logger.error("Unable to fetch categories with txnType -> {}", txnType);
            throw new DbAccessException("Unable to fetch categories with txnType -> " + txnType, ex);
        }
    }

    @Override
    public Category createCategory(Category category) {
        logger.info("Creating new category with title -> {}", category.getTitle());

        try {
            category.setLogs(AuditLog.newLog("system"));
            return categoryRepository.save(category);
        } catch (DataAccessException ex) {
            logger.error("Unable to create category with title -> {}", category.getTitle(), ex);
            throw new DbAccessException("Unable to create category with title -> " + category.getTitle(), ex);
        }
    }

    @Override
    public Category updateCategoryById(String id, Category updated) {
        logger.info("Updating category with ID -> {}", id);

        try {
            // insert custom validation logic

            return categoryRepository.findById(id)
                    .map(existing -> {
                        // Update only allowed fields
                        existing.setTitle(updated.getTitle());
                        existing.setDescription(updated.getDescription());
                        existing.setTxnType(updated.getTxnType());
                        existing.setLogs(updated.getLogs().modifiedBy("navneet - updated"));

                        // Save and return DTO
                        Category saved = categoryRepository.save(existing);

                        logger.info("Successfully updated transaction: {}", id);
                        return saved;
                    })
                    .orElseThrow(() -> {
                        logger.error("Category not found with ID -> {}", id);
                        return new ResourceNotFound("Category not found with ID ->  " + id);
                    });
        } catch (DataAccessException ex) {
            logger.error("Database error while updating category with ID -> {}", id, ex);
            throw new DbAccessException("Database error while updating category with ID -> " + id, ex);
        }
    }

    @Override
    public void deleteCategoryById(String id) {
        logger.info("Deleting category with ID -> {}", id);

        try {
            categoryRepository.deleteById(id);

            logger.debug("[Success] Deleted category with ID -> {}", id);
        } catch (DataAccessException ex) {
            logger.error("[Error] Database error while updating category with ID -> {}", id, ex);
            throw new DbAccessException("Database error while updating category with ID -> " + id, ex);
        }
    }
}
