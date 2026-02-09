package com.omi.ecom.Service;

import com.omi.ecom.GlobleExceptions.APIException;
import com.omi.ecom.GlobleExceptions.ResourceNotFoundException;
import com.omi.ecom.Model.Cart;
import com.omi.ecom.Model.Category;
import com.omi.ecom.Model.Product;
import com.omi.ecom.Payload.CartDTO;
import com.omi.ecom.Payload.ProductDTO;
import com.omi.ecom.Payload.ProductResponse;
import com.omi.ecom.Repository.CartRepository;
import com.omi.ecom.Repository.CategoryRepository;
import com.omi.ecom.Repository.ProductRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.util.List;
import java.util.stream.Collector;
import java.util.stream.Collectors;


@Service
public class ProductServiceImp implements ProductService{

    @Autowired
    ProductRepository productRepository;

    @Autowired
    CategoryRepository categoryRepository;

    @Autowired
    ModelMapper modelMapper;

    @Autowired
    CartRepository cartRepository;

    @Autowired
    private FileServices fileServices;

    @Autowired
    CartServiceImpl cartService;

    @Value("${project.image}")
    private String path;



    @Override
    public ProductDTO addProduct(Long categoryId, ProductDTO productDTO)
    {
        Category category=categoryRepository.findById(categoryId)
                .orElseThrow(()-> new ResourceNotFoundException("Category" ,"categoryId",categoryId));

        Product product=modelMapper.map(productDTO,Product.class);
        //Checking
        Product alreadyExist=productRepository.findByProductName(product.getProductName());

if(alreadyExist!=null) {

 throw new APIException("Product already  Exist By The Name");

}
    product.setImage("default.png");
    product.setCategory(category);
    double specialPrice = product.getPrice() - (product.getDiscount() * 0.01 * product.getPrice());
    product.setSpecialPrice(specialPrice);
    Product savedProduct = productRepository.save(product);

    return modelMapper.map(savedProduct, ProductDTO.class);


    }








    @Override
    public ProductResponse getAllProduct(Integer pageNumber,Integer pageSize,String sortBy,String sortOrder) {


        Sort sortByAndOrder=sortOrder.equalsIgnoreCase("asc")?Sort.by(sortBy).ascending():Sort.by(sortBy).descending();

        Pageable pageDetails= PageRequest.of(pageNumber,pageSize,sortByAndOrder);

        Page<Product> productPage=productRepository.findAll(pageDetails);

        List<Product> products =productPage.getContent();


//          List<Product> products=productRepository.findAll();

          if(products.size()==0){
              throw new APIException("No Product exist Please Add Product");
          }

          List<ProductDTO> productsDTOS=products.stream().map(product -> modelMapper.map(product,ProductDTO.class)).toList();

          ProductResponse productResponse =new ProductResponse();

        productResponse.setContent(productsDTOS);
        productResponse.setPageNumber(productPage.getNumber());
        productResponse.setPageSize(productPage.getSize());
        productResponse.setTotalPages(productPage.getTotalPages());
        productResponse.setLastPage(productPage.getNumber()==productPage.getTotalPages()-1);
        productResponse.setTotalElement(productPage.getTotalElements());

          return productResponse;

    }

    @Override

    public ProductResponse getProductByCategory(Long categoryId,Integer pageNumber,Integer pageSize,String sortBy,String sortOrder) {
        Category category=categoryRepository.findById(categoryId)
                .orElseThrow(()-> new ResourceNotFoundException("Category" ,"categoryId",categoryId));



        Sort sortByAndOrder=sortOrder.equalsIgnoreCase("asc")?Sort.by(sortBy).ascending():Sort.by(sortBy).descending();

        //factory method .of()
        Pageable pageDetails= PageRequest.of(pageNumber,pageSize,sortByAndOrder);

        Page<Product> productPage=productRepository.findByCategoryOrderByPriceAsc(category,pageDetails);

        List<Product> products =productPage.getContent();

        //List<Product> products=productRepository.findByCategoryOrderByPriceAsc(category);

        if(products.size()==0)
        {
        throw new APIException("No Product exist Please Add Product");
        }

        List<ProductDTO> productsDTOS=products.stream().map(product -> modelMapper.map(product,ProductDTO.class)).toList();


        ProductResponse productResponse =new ProductResponse();
        productResponse.setContent(productsDTOS);
        productResponse.setPageNumber(productPage.getNumber());
        productResponse.setPageSize(productPage.getSize());
        productResponse.setTotalPages(productPage.getTotalPages());
        productResponse.setLastPage(productPage.getNumber()==productPage.getTotalPages()-1);
        productResponse.setTotalElement(productPage.getTotalElements());

        return productResponse;


    }

    @Override
    public ProductResponse getProductByKeyword(String keyword,Integer pageNumber,Integer pageSize,String sortBy,String sortOrder) {


        Sort sortByAndOrder=sortOrder.equalsIgnoreCase("asc")?Sort.by(sortBy).ascending():Sort.by(sortBy).descending();

        //factory method .of()
        Pageable pageDetails= PageRequest.of(pageNumber,pageSize,sortByAndOrder);

        Page<Product> productPage=productRepository.findByProductNameLikeIgnoreCase( '%'+keyword+'%',pageDetails);

        List<Product> products =productPage.getContent();


        if(products.size()==0){
            throw new APIException("No Product exist Please Add Product");
        }

        List<ProductDTO> productsDTOS=products.stream().map(product -> modelMapper.map(product,ProductDTO.class)).toList();

        ProductResponse productResponse =new ProductResponse();
        productResponse.setContent(productsDTOS);

        productResponse.setPageNumber(productPage.getNumber());
        productResponse.setPageSize(productPage.getSize());
        productResponse.setTotalPages(productPage.getTotalPages());
        productResponse.setLastPage(productPage.getNumber()==productPage.getTotalPages()-1);
        productResponse.setTotalElement(productPage.getTotalElements());


        return productResponse;


    }

    @Override
    public ProductDTO updateProduct(Long productId , ProductDTO productDTO) {

        Product existingProduct= productRepository.findById(productId).orElseThrow(()->new ResourceNotFoundException("Product","productId",productId));
        Product product=modelMapper.map(productDTO,Product.class);

        existingProduct.setProductName(product.getProductName());
        existingProduct.setDiscount(product.getDiscount());
        existingProduct.setDescription(product.getDescription());
        existingProduct.setQuantity(product.getQuantity());
        existingProduct.setPrice(product.getPrice());
        existingProduct.setCategory(product.getCategory());
        double specialPrice=product.getPrice()-(  product.getDiscount()*0.01 * product.getPrice());
        existingProduct.setSpecialPrice(specialPrice);

       productRepository.save(existingProduct);

       List<Cart>carts=cartRepository.findCartsByProductId(productId);

       List<CartDTO> cartDTOList =carts.stream().map(cart -> {
           CartDTO cartDTO = modelMapper.map(cart, CartDTO.class);
           List<ProductDTO> productDTOS = cart.getCartItems().stream()
                   .map(p -> modelMapper.map(p.getProduct(), ProductDTO.class))
                   .collect(Collectors.toList());
           cartDTO.setProducts(productDTOS);
           return cartDTO;
       }).collect(Collectors.toList());

       cartDTOList.forEach(cart->{
           cartService.updateProductInCarts(cart.getCartId(),productId);

       });

       return modelMapper.map(existingProduct,ProductDTO.class);



    }

    @Override
    public ProductDTO deleteProduct(Long productId) {

        Product savedProduct=productRepository.findById(productId)
                .orElseThrow(()->new ResourceNotFoundException("Product" ,"productId", productId));

        List<Cart>cartList=cartRepository.findCartsByProductId(productId);

        cartList.forEach(cart ->{
             cartService.deleteProductFromCart(cart.getCartId(),productId);
        });

        productRepository.delete(savedProduct);
        return modelMapper.map(savedProduct,ProductDTO.class);

    }

    @Override
    public ProductDTO updateProductImage(Long productId, MultipartFile image) throws IOException {

        //Get the Product from DB

        Product productFromDb=productRepository.findById(productId)
                .orElseThrow(()->new ResourceNotFoundException("Product","productId",productId));

        //Update image to server
        //Get the file name of the uploaded image
//        String path ="images/";
        String fileName=fileServices.uplodeImage(path,image);


        //Update the new file name to the product
        productFromDb.setImage(fileName);

        //save updated Product in DB
        Product updatedProduct=productRepository.save(productFromDb);

        //return DTO after mapping product to DTO
         return modelMapper.map(updatedProduct,ProductDTO.class);


    }


}
