package com.omi.ecom.Service;
import com.omi.ecom.GlobleExceptions.APIException;
import com.omi.ecom.GlobleExceptions.ResourceNotFoundException;
import com.omi.ecom.Model.Category;
import com.omi.ecom.Payload.CategoryDTO;
import com.omi.ecom.Payload.CategoryResponse;
import com.omi.ecom.Repository.CategoryRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;



@Service
public class CategoryServiceImpl implements CategoryService{

    @Autowired
    CategoryRepository categoryRepository;
    @Autowired
    ModelMapper modelMapper;
//    List<Category> categories=new ArrayList<>();
//public Long id=1L;





    @Override
    public CategoryDTO createCategory(CategoryDTO categoryDTO) {
Category convertedTOEntityCategory= modelMapper.map(categoryDTO,Category.class);
Category isExistCategory=categoryRepository.findByCategoryName(convertedTOEntityCategory.getCategoryName());

if(isExistCategory!=null){
    throw new APIException( "Category  already  exist  "+ convertedTOEntityCategory.getCategoryName());
}
 Category savedCategory  = categoryRepository.save(convertedTOEntityCategory);
//CategoryDTO savedCategoryDTO=modelMapper.map(savedCategory,CategoryDTO.class);
return modelMapper.map(savedCategory,CategoryDTO.class);
    }





    @Override
    public CategoryResponse getAllCategories(Integer pageNumber,Integer pageSize,String sortBy,String sortOrder ) {


        Sort sortByAndOrder=sortOrder.equalsIgnoreCase("asc")?Sort.by(sortBy).ascending():Sort.by(sortBy).descending();

        Pageable pageDetails= PageRequest.of(pageNumber,pageSize,sortByAndOrder);

        Page<Category> categoryPage=categoryRepository.findAll(pageDetails);

        List<Category> categories =categoryPage.getContent();
        if(categories.isEmpty()){
            throw new APIException("No Category Exist Till Now");
        }

        List<CategoryDTO> categoryDTOS=categories.stream().map(category ->modelMapper.map(category,CategoryDTO.class)).toList();
        CategoryResponse categoryResponse=new CategoryResponse();
        categoryResponse.setContent(categoryDTOS);
        categoryResponse.setPageNumber(categoryPage.getNumber());
        categoryResponse.setPageSize(categoryPage.getSize());
        categoryResponse.setTotalPages(categoryPage.getTotalPages());
        categoryResponse.setLastPage(categoryPage.getNumber()==categoryPage.getTotalPages()-1);
        categoryResponse.setTotalElement(categoryPage.getTotalElements());

        return categoryResponse;
    }




    @Override
    public CategoryDTO deleteCategory(Long categoryId) {
  Category category= categoryRepository
          .findById(categoryId)
          .orElseThrow(()->new ResourceNotFoundException("Category","categoryId",categoryId));
//Category category=categories.stream()
//        .filter(c-> c.getCategoryId()
//        .equals(categoryId)).
//        findFirst().
//        orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND,"Deletion Not Possible"));
categoryRepository.delete(category);
return  modelMapper.map(category,CategoryDTO.class);
    }






//    @Override
//    public CategoryDTO updateCategory(CategoryDTO categoryDTO,Long categoryId) {
//       //Category existingCategory= categoryRepository.findById(categoryId)
//         //       .orElseThrow(()->new ResourceNotFoundException( "Category","Cant be updated",categoryId));
////My implementation
////myimplementation    //   for(Category it:categories){
////
////       if(categoryId==it.getCategoryId()){
////           it.setCategoryName(category.getCategoryName());
////           break;
////       }
////
////   }
////
////   return category;  List<Category> categories=categoryRepository.findAll();
////        List<Category> categories=categoryRepository.findAll();
////        Optional<Category> optionalCategory=categories.stream().filter(c->c.getCategoryId().equals(categoryId)).findFirst();
////
////        if(optionalCategory.isPresent())
////        {
////
////            Category  existingCategory=optionalCategory.get();
////
////            existingCategory.setCategoryName(category.getCategoryName());
////            existingCategory.setCategoryId(categoryId);
////
////            categoryRepository.save(existingCategory);
////
////            return existingCategory;
////        }
//
////        Category convertedTOModelCategory= modelMapper.map(categoryDTO,Category.class);
//        Category convertedCategoryInModel=modelMapper.map(categoryDTO,Category.class);
//            convertedCategoryInModel.setCategoryId(categoryId);
//
//           Category savedCategory=categoryRepository.save(convertedCategoryInModel);
//
//            return modelMapper.map(savedCategory,CategoryDTO.class) ;
//
//
//    }
@Override
public CategoryDTO updateCategory(CategoryDTO categoryDTO, Long categoryId) {

    Category existingCategory = categoryRepository
            .findById(categoryId)
            .orElseThrow(() -> new ResourceNotFoundException("Category", "categoryId", categoryId));

    // update only fields present in DTO
    existingCategory.setCategoryName(categoryDTO.getCategoryName());

    Category savedCategory = categoryRepository.save(existingCategory);

    return modelMapper.map(savedCategory, CategoryDTO.class);
}




}
