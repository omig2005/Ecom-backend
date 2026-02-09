package com.omi.ecom.Controller;


import com.omi.ecom.GlobleExceptions.APIException;
import com.omi.ecom.Model.Cart;
import com.omi.ecom.Payload.CartDTO;
import com.omi.ecom.Repository.CartRepository;
import com.omi.ecom.Service.CartService;
import com.omi.ecom.Util.AuthUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class CartController {

    @Autowired
    private CartService cartService;

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private AuthUtil authUtil;

    @PostMapping("/carts/products/{productId}/quantity/{quantity}")
    public ResponseEntity<CartDTO> addProductToCart(@PathVariable  Long productId, @PathVariable Integer quantity){

        CartDTO cartDTO=cartService.addProductToCart(productId ,quantity);

        return new ResponseEntity<>(cartDTO , HttpStatus.CREATED);
    }

    @GetMapping("/carts")
    public ResponseEntity<List<CartDTO>> getCarts(){

        List<CartDTO> cartDTOList=cartService.getAllCarts();

        return new ResponseEntity<List<CartDTO>>(cartDTOList,HttpStatus.FOUND);


    }

    @GetMapping("/carts/users/cart")
    public ResponseEntity<CartDTO>getCartById(){
        String emailId =authUtil.loggedInEmail();

        Cart cart=cartRepository.findCartByEmail(emailId);

        if(cart==null){
             throw new APIException("No cart exist by this email ");
        }
        Long cartId=cart.getCartId();

        CartDTO cartDTO=cartService.getCart(emailId ,cartId);
        return new ResponseEntity<>(cartDTO,HttpStatus.OK);

    }
    @PutMapping("/cart/products/{productId}/quantity/{operation}")
    public  ResponseEntity<CartDTO> updateCartProduct(@PathVariable Long productId,@PathVariable String operation ){

       CartDTO cartDTO= cartService.updateProductQuantityInCart(productId,operation.equalsIgnoreCase("delete")?-1:1);

       return  new ResponseEntity<CartDTO>(cartDTO,HttpStatus.OK);

    }

    @DeleteMapping("/cart/{cartId}/product/{productId}")
    public ResponseEntity<String>deleteProductFromCart(@PathVariable Long cartId ,@PathVariable Long productId){

        String status =cartService.deleteProductFromCart(cartId,productId);
        return new ResponseEntity<String>(status,HttpStatus.OK);



    }







}
