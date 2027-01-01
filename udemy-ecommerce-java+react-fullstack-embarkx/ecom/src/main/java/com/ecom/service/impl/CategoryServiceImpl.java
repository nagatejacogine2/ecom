package com.ecom.service.impl;

import com.ecom.exceptions.APIException;
import com.ecom.exceptions.ResourceNotFoundException;
import com.ecom.model.Category;
import com.ecom.payload.CategoryDTO;
import com.ecom.payload.CategoryResponse;
import com.ecom.repositories.CategoryRepository;
import com.ecom.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import javax.swing.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service("categoryServiceImpl")
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final ModelMapper modelMapper;

    @Override
    public CategoryResponse getAllCategories(Integer pageNumber, Integer pageSize, String sortBy, String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending()
                                                                : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(pageNumber, pageSize, sort);
        Page<Category> categoriePage = categoryRepository.findAll(pageable);
        List<Category> categories = categoriePage.getContent();
        if (categories.isEmpty())
            throw new APIException("No Category created till now");
        CategoryResponse categoryResponse = new CategoryResponse();
        List<CategoryDTO> categoryDTOS = categories.stream()
                .map(c -> modelMapper.map(c, CategoryDTO.class))
                .toList();
        categoryResponse.setContent(categoryDTOS);
        categoryResponse.setPageNumber(categoriePage.getNumber());
        categoryResponse.setPageSize(categoriePage.getSize());
        categoryResponse.setTotalElements(categoriePage.getTotalElements());
        categoryResponse.setTotalPages(categoriePage.getTotalPages());
        categoryResponse.setLastPage(categoriePage.isLast());
        categoryResponse.setHasPreviousPage(categoriePage.hasPrevious());

        return categoryResponse;
    }

    @Override
    public String addCategory(CategoryDTO category) {
        Optional<Category> existingCategory = categoryRepository.findByCategoryName(category.getCategoryName());
        if (existingCategory.isPresent()) {
            throw new APIException("Category already exists");
        }
        Category savedCategory = new Category();
        savedCategory.setCategoryName(category.getCategoryName());
        categoryRepository.save(savedCategory);
        return "Category added successfully";
    }

    @Override
    public String deleteCategory(Long categoryId) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "categoryId", String.valueOf(categoryId)));
        categoryRepository.delete(category);
        return "Category deleted successfully";
    }

    @Override
    public CategoryDTO updateCategory(CategoryDTO categoryReq, Long categoryId) {
        Category existingCategory = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Resource Not Found"));
        existingCategory.setCategoryName(categoryReq.getCategoryName());
        Category updatedCategory = categoryRepository.save(existingCategory);
        CategoryDTO savedDTO =  modelMapper.map(updatedCategory, CategoryDTO.class);
        return savedDTO;
    }
}
