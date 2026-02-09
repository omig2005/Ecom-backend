package com.omi.ecom.Service;


import com.omi.ecom.GlobleExceptions.APIException;
import com.omi.ecom.GlobleExceptions.ResourceNotFoundException;
import com.omi.ecom.Model.Cart;
import com.omi.ecom.Model.CartItem;
import com.omi.ecom.Model.Product;
import com.omi.ecom.Payload.CartDTO;
import com.omi.ecom.Payload.ProductDTO;
import com.omi.ecom.Repository.CartItemRepository;
import com.omi.ecom.Repository.CartRepository;
import com.omi.ecom.Repository.ProductRepository;
import com.omi.ecom.Util.AuthUtil;
import jakarta.transaction.Transactional;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class CartServiceImpl implements CartService {

    @Autowired
    CartRepository cartRepository;

    @Autowired
    ModelMapper modelMapper;

    @Autowired
    AuthUtil authUtil;

    @Autowired
    CartItemRepository cartItemRepository;

    @Autowired
    ProductRepository productRepository;


    @Override
    public CartDTO addProductToCart(Long productId, Integer quantity) {
        //Find existing cart or create One
        Cart cart = createCart();

        //Retrieve Product Details
        Product product = productRepository.findById(productId).orElseThrow(() -> new ResourceNotFoundException("Product ", "productId", productId));

        //Perform Validation

        CartItem cartItem = cartItemRepository
                .findCartItemByCartIdAndProductId
                        (cart.getCartId(), productId);
        if (cartItem != null) {
            throw new APIException("Product " + product.getProducts() + "already exist");
        }
        if (product.getQuantity() < quantity) {
            throw new APIException("Product " + product.getProducts() + "Not in Stock");
        }

        //Create Cart Item
        CartItem newCartItem = new CartItem();
        newCartItem.setProduct(product);
        newCartItem.setCart(cart);
        newCartItem.setQuantity(quantity);
        newCartItem.setProductPrice(product.getPrice());
        newCartItem.setDiscount(product.getDiscount());


        //Save Cart Items
        cartItemRepository.save(newCartItem);
        cart.getCartItems().add(newCartItem);
        //leaving it
//        product.setQuantity(product.getQuantity()-quantity);

        product.setQuantity(product.getQuantity());
        //previously exist items
        cart.setTotalPrice(cart.getTotalPrice() + (product.getSpecialPrice() * quantity));
        cartRepository.save(cart);

        //Return updated cart


        CartDTO cartDTO = modelMapper.map(cart, CartDTO.class);
        List<CartItem> cartItems = cart.getCartItems();
        Stream<ProductDTO> productDTOStream = cartItems.stream().map(item -> {
            ProductDTO prod = modelMapper.map(item.getProduct(), ProductDTO.class);
            prod.setQuantity(item.getQuantity());
            return prod;
        });

        cartDTO.setProducts(productDTOStream.toList());
        return cartDTO;
    }

    @Override
    public List<CartDTO> getAllCarts() {
        List<Cart> carts = cartRepository.findAll();

        if (carts.size() == 0) {
            throw new APIException("No cart exists");
        }

        List<CartDTO> cartDTOs = carts.stream().map(cart -> {
            CartDTO cartDTO = modelMapper.map(cart, CartDTO.class);

            List<ProductDTO> products = cart.getCartItems().stream().map(cartItem -> {
                ProductDTO productDTO = modelMapper.map(cartItem.getProduct(), ProductDTO.class);
                productDTO.setQuantity(cartItem.getQuantity()); // Set the quantity from CartItem
                return productDTO;
            }).collect(Collectors.toList());


            cartDTO.setProducts(products);

            return cartDTO;

        }).collect(Collectors.toList());

        return cartDTOs;
    }

    @Override
    public CartDTO getCart(String emailId, Long cartId) {
        Cart cart = cartRepository.findCartByEmailIdAndCartId(emailId, cartId);

        if (cart == null) {
            throw new ResourceNotFoundException("Cart ", "cartId", cartId);
        }

        CartDTO cartDTO = modelMapper.map(cart, CartDTO.class);

        cart.getCartItems().forEach(c -> c.getProduct().setQuantity(c.getQuantity()));

        List<ProductDTO> productDTOS = cart.getCartItems().stream().map(prod -> modelMapper.map(prod.getProduct(), ProductDTO.class)).collect(Collectors.toList());
        cartDTO.setProducts(productDTOS);
        return cartDTO;
    }

    @Override
    @Transactional  //for rollback purpose in transaction
    public CartDTO updateProductQuantityInCart(Long productId, Integer quantity) {
        String email = authUtil.loggedInEmail();
        Cart usercart = cartRepository.findCartByEmail(email);
        Long cartId = usercart.getCartId();

        Cart cart = cartRepository.findById(cartId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart ", "cartId", cartId));

        Product product = productRepository.
                findById(productId).orElseThrow(() ->
                        new ResourceNotFoundException("Product ", "productId", productId));

        if (product.getQuantity() < quantity) {
            throw new APIException("Product " + product.getProducts() + "Not in Stock");
        }
        CartItem cartItem = cartItemRepository.findCartItemByCartIdAndProductId(cartId,productId);

        if (cart == null) {
            throw new APIException("Product " + product.getProducts() + "not available in Cart");
        }

        cartItem.setProductPrice(product.getSpecialPrice());
        cartItem.setQuantity(cartItem.getQuantity() + quantity);
        cartItem.setDiscount(product.getDiscount());
        cart.setTotalPrice(cart.getTotalPrice() + (quantity * cartItem.getProductPrice()));
        cartRepository.save(cart);
        CartItem updatedItem = cartItemRepository.save(cartItem);

        if (updatedItem.getQuantity() == 0) {
            cartItemRepository.deleteById(updatedItem.getCartItemId());
        }


        //CREATING DTO OBJECT

        CartDTO cartDTO = modelMapper.map(cart, CartDTO.class);
        List<CartItem> cartItems = cart.getCartItems();
        Stream<ProductDTO> productDTOStream = cartItems.stream().map(item -> {
            ProductDTO prod = modelMapper.map(item.getProduct(), ProductDTO.class);
            prod.setQuantity(item.getQuantity());
            return prod;
        });

        cartDTO.setProducts(productDTOStream.toList());
        return cartDTO;
    }

    @Override
    public String deleteProductFromCart(Long cartId, Long productId) {

        Cart cart = cartRepository.findById(cartId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart ", "cartId", cartId));

        CartItem cartItem = cartItemRepository.findCartItemByCartIdAndProductId(cartId, productId);

        if (cartItem == null) {
            throw new ResourceNotFoundException("Product ", "productId", productId);
        }

        cart.setTotalPrice(cart.getTotalPrice() -
                (cartItem.getQuantity() * cartItem.getProductPrice()));
        cartItemRepository.deleteCartItemByCartIdAndProductId(cartId, productId);

        return "Product" + cartItem.getProduct().getProductName() + "is Removed";
    }

    @Override
    public void updateProductInCarts(Long cartId, Long productId) {

        Cart cart = cartRepository.findById(cartId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart ", "cartId", cartId));

        Product product = productRepository.
                findById(productId).orElseThrow(() ->
                        new ResourceNotFoundException("Product ", "productId", productId));

        CartItem cartItem = cartItemRepository.findCartItemByCartIdAndProductId(cartId, productId);

        if (cartItem == null) {
            throw new APIException("Product" + product.getProductName() + "not available");
        }

        //1000 -100*2  -->remove price of old product
        double reducedPrice = cart.getTotalPrice()
                - (cartItem.getProductPrice() * cartItem.getQuantity());

        // 300
        cartItem.setProductPrice(product.getSpecialPrice());

        //800 initially  ---> finally 800 +300==1100
        cart.setTotalPrice(reducedPrice + (cartItem.getProductPrice() * cartItem.getQuantity()));

        cartItem = cartItemRepository.save(cartItem);


    }

    private Cart createCart() {
        Cart userCart = cartRepository.findCartByEmail(authUtil.loggedInEmail());
        if (userCart != null) {
            return userCart;
        }
        Cart cart = new Cart();
        cart.setTotalPrice(0.00);
        cart.setUser(authUtil.loggedInUser());
        Cart newCart = cartRepository.save(cart);
        return newCart;
    }
}
