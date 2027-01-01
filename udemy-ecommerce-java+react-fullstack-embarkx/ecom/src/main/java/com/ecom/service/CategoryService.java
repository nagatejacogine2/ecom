package com.ecom.service;

import com.ecom.model.Category;
import com.ecom.payload.CategoryDTO;
import com.ecom.payload.CategoryResponse;

import java.util.List;

public interface CategoryService {

    CategoryResponse getAllCategories(Integer pageNumber, Integer pageSize, String sortBy, String sortDir);
    String addCategory(CategoryDTO category);
    String deleteCategory(Long categoryId);

    CategoryDTO updateCategory(CategoryDTO categoryReq, Long categoryId);
}
