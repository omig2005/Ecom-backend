package com.omi.ecom.Payload;

import java.util.List;

public class CategoryResponse {

   private List<CategoryDTO>content;
   private Integer pageNumber;
   private Integer pageSize;
   private Long totalElement;
   private Integer totalPages;
   private boolean lastPage;


   public Integer getPageSize() {
      return pageSize;
   }

   public void setPageSize(Integer pageSize) {
      this.pageSize = pageSize;
   }

   public Integer getPageNumber() {
      return pageNumber;
   }

   public void setPageNumber(Integer pageNumber) {
      this.pageNumber = pageNumber;
   }

   public Long getTotalElement() {
      return totalElement;
   }

   public void setTotalElement(Long totalElement) {
      this.totalElement = totalElement;
   }

   public Integer getTotalPages() {
      return totalPages;
   }

   public void setTotalPages(Integer totalPages) {
      this.totalPages = totalPages;
   }

   public boolean isLastPage() {
      return lastPage;
   }

   public void setLastPage(boolean lastPage) {
      this.lastPage = lastPage;
   }

   public List<CategoryDTO> getContent() {
      return content;
   }

   public void setContent(List<CategoryDTO> content) {
      this.content = content;
   }
}
