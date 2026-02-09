package com.omi.ecom.Controller;


import com.omi.ecom.Config.MyConstants;
import com.omi.ecom.Model.Category;
import com.omi.ecom.Payload.CategoryDTO;
import com.omi.ecom.Payload.CategoryResponse;
import com.omi.ecom.Service.CategoryService;
import com.omi.ecom.Service.CategoryServiceImpl;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

@RestController
public class CategoryController {


private CategoryService categoryService;

public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }



    @GetMapping("/api/public/categories")
public ResponseEntity<CategoryResponse> getAllCategories(  @RequestParam(name = "pageNumber", defaultValue = MyConstants.PAGE_NUMBER  ,required = false) Integer pageNumber,
                                                           @RequestParam(name = "pageSize", defaultValue = MyConstants.PAGE_SIZE,required = false) Integer pageSize,
                                                           @RequestParam(name = "sortBy", defaultValue = MyConstants.SORT_BY_CATEGORY,required = false) String sortBy,
                                                           @RequestParam(name = "sortOrder", defaultValue = MyConstants.SORTING_ORDER,required = false) String sortOrder){

    CategoryResponse categoryResponse=categoryService.getAllCategories(pageNumber,pageSize,sortBy,sortOrder);
    return  new ResponseEntity<>(categoryResponse,HttpStatus.OK);
}



@PostMapping("/api/admin/categories")
public ResponseEntity<CategoryDTO> createCategory( @Valid @RequestBody CategoryDTO categoryDTO){

       CategoryDTO savedCategoryDTO=  categoryService.createCategory(categoryDTO);

    return new ResponseEntity<>(savedCategoryDTO,HttpStatus.CREATED);

}



@DeleteMapping("/api/admin/categories/{categoryId}")
    public ResponseEntity<CategoryDTO> deleteCategory(@PathVariable Long  categoryId){


        CategoryDTO deletedCategory=  categoryService.deleteCategory(categoryId);

    return new ResponseEntity<>(deletedCategory, HttpStatus.OK);

}
//} catch (ResponseStatusException e) {
//    return new ResponseEntity<>(e.getReason(),e.getStatusCode());
//}



@PutMapping("/api/admin/categories/{categoryId}")
public ResponseEntity<CategoryDTO> updateCategory(@Valid  @RequestBody CategoryDTO categoryDTO,@PathVariable Long categoryId){
    CategoryDTO updatedCategoryDTO=categoryService.updateCategory(categoryDTO,categoryId);
     return new ResponseEntity<>(updatedCategoryDTO,HttpStatus.OK);

}




}
