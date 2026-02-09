package com.omi.ecom.Service;

import com.omi.ecom.Model.Category;
import com.omi.ecom.Payload.CategoryDTO;
import com.omi.ecom.Payload.CategoryResponse;
import org.springframework.stereotype.Service;

import java.util.List;


public interface CategoryService {

 CategoryDTO createCategory(CategoryDTO categoryDTO);

 CategoryResponse getAllCategories(Integer pageNumber, Integer pageSize, String sortBy, String sortOrder);

CategoryDTO deleteCategory(Long categoryId);

 CategoryDTO updateCategory(CategoryDTO categoryDTO,Long categoryId);


}
