package com.omi.ecom.Controller;
import com.omi.ecom.Config.MyConstants;
import com.omi.ecom.Model.Product;
import com.omi.ecom.Payload.ProductDTO;
import com.omi.ecom.Payload.ProductResponse;
import com.omi.ecom.Repository.ProductRepository;
import com.omi.ecom.Service.ProductService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api")
public class ProductController {

 @Autowired
 ProductRepository productRepository;


 @Autowired
ProductService  productService;

@PostMapping("/admin/categories/{categoryId}/product")
public ResponseEntity<ProductDTO> addProduct(@Valid @RequestBody ProductDTO productDTO , @PathVariable Long categoryId) {


        ProductDTO savedProductDTO = productService.addProduct(categoryId, productDTO);
        return new ResponseEntity<>(savedProductDTO, HttpStatus.CREATED);

}


@GetMapping("/public/products")
    public ResponseEntity<ProductResponse> getAllProduct( @RequestParam(name = "pageNumber", defaultValue = MyConstants.PAGE_NUMBER  ,required = false) Integer pageNumber,
                                                          @RequestParam(name = "pageSize", defaultValue = MyConstants.PAGE_SIZE,required = false) Integer pageSize,
                                                          @RequestParam(name = "sortBy", defaultValue = MyConstants.SORT_BY_PRODUCT,required = false) String sortBy,
                                                          @RequestParam(name = "sortOrder", defaultValue = MyConstants.SORTING_ORDER,required = false) String sortOrder){

    ProductResponse productResponse=productService.getAllProduct( pageNumber,pageSize,sortBy,sortOrder);
    return new ResponseEntity<>(productResponse,HttpStatus.OK);
}


    @GetMapping("/public/categories/{categoryId}/products")
    public ResponseEntity<ProductResponse> getProductsByCategory(@PathVariable Long categoryId ,
                                                                 @RequestParam(name = "pageNumber", defaultValue = MyConstants.PAGE_NUMBER  ,required = false) Integer pageNumber,
                                                                 @RequestParam(name = "pageSize", defaultValue = MyConstants.PAGE_SIZE,required = false) Integer pageSize,
                                                                 @RequestParam(name = "sortBy", defaultValue = MyConstants.SORT_BY_PRODUCT,required = false) String sortBy,
                                                                 @RequestParam(name = "sortOrder", defaultValue = MyConstants.SORTING_ORDER,required = false) String sortOrder){

    ProductResponse productResponse=productService.getProductByCategory(categoryId,pageNumber,pageSize,sortBy,sortOrder);

    return new ResponseEntity<>(productResponse,HttpStatus.OK);

}


    @GetMapping("/public/products/keyword/{keyword}")
    public ResponseEntity<ProductResponse> getProductsByKeyword(@PathVariable String  keyword,
                                                                @RequestParam(name = "pageNumber", defaultValue = MyConstants.PAGE_NUMBER  ,required = false) Integer pageNumber,
                                                                @RequestParam(name = "pageSize", defaultValue = MyConstants.PAGE_SIZE,required = false) Integer pageSize,
                                                                @RequestParam(name = "sortBy", defaultValue = MyConstants.SORT_BY_PRODUCT,required = false) String sortBy,
                                                                @RequestParam(name = "sortOrder", defaultValue = MyConstants.SORTING_ORDER,required = false) String sortOrder){

        ProductResponse productResponse=productService.getProductByKeyword(keyword,pageNumber,pageSize,sortBy,sortOrder);

        return new ResponseEntity<>(productResponse,HttpStatus.OK);

    }

    @PutMapping("/admin/products/{productId}")
    public ResponseEntity<ProductDTO> updateProduct(@Valid   @PathVariable Long productId,@RequestBody ProductDTO productDTO){

     ProductDTO updatedProductDTO=productService.updateProduct(productId,productDTO);

    return new ResponseEntity<>(productDTO,HttpStatus.ACCEPTED);

    }


    @DeleteMapping("/admin/products/{productId}")
    public ResponseEntity<ProductDTO> deleteProduct( @PathVariable Long productId){

    ProductDTO productDTO=productService.deleteProduct(productId);

    return new ResponseEntity<>(productDTO ,HttpStatus.ACCEPTED);
    }

    @PutMapping("/product/{productId}/image")
    public ResponseEntity<ProductDTO> updateProductImage (@PathVariable Long productId , @RequestParam("image") MultipartFile image) throws IOException {

     ProductDTO updatedImageDTO=productService.updateProductImage(productId,image);

     return new ResponseEntity<>(updatedImageDTO,HttpStatus.ACCEPTED);

    }



}
