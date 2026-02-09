package com.omi.ecom.Payload;

import jakarta.validation.constraints.Size;

public class CategoryDTO {

    private Long categoryId;
    @Size(min = 5 ,max = 10,message = "Category name should hav at least 5 and at max 10 character")
    private String categoryName;

    public  CategoryDTO(){

    }

    public CategoryDTO(Long categoryId, String categoryName) {
        this.categoryId = categoryId;
        this.categoryName = categoryName;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

}
