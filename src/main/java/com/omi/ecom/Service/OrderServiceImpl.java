package com.omi.ecom.Service;

import com.omi.ecom.GlobleExceptions.APIException;
import com.omi.ecom.GlobleExceptions.ResourceNotFoundException;
import com.omi.ecom.Model.*;
import com.omi.ecom.Payload.OrderDTO;
import com.omi.ecom.Payload.OrderItemDTO;
import com.omi.ecom.Repository.*;
import com.omi.ecom.Util.AuthUtil;
import jakarta.transaction.Transactional;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class OrderServiceImpl implements OrderService{

    @Autowired
    CartRepository cartRepository;

    @Autowired
    ModelMapper modelMapper;

    @Autowired
    CartService cartService;

    @Autowired
    OrderRepository orderRepository;

    @Autowired
    ProductRepository productRepository;

    @Autowired
    AuthUtil authUtil;

    @Autowired
    PaymentRepository paymentRepository;

    @Autowired
    AddressRepository addressRepository;

    @Autowired
    OrderItemRepository orderItemRepository;


    @Override
    @Transactional
    public OrderDTO placeOrder(String emailId, Long addressId, String pgName
            , String pgPaymentId, String paymentMethod,
            String pgStatus,String pgResponseMessage) {

        //GETTING USER CART


       Cart cart=cartRepository.findCartByEmail(emailId);

       if(cart ==null){
            throw new ResourceNotFoundException("Cart" ,"email" ,emailId);
       }
        Address address=addressRepository.findById(addressId).orElseThrow(()->new ResourceNotFoundException("Address " ,"address_id",addressId));

        //CREATE A NEW ORDER WITH PAYMENT INFO

        Order order=new Order();
        order.setEmail(emailId);
        order.setOrderDate(LocalDate.now());
        order.setTotalAmount(cart.getTotalPrice());
        order.setOrderStatus("Order Accepted !");
        order.setAddress(address);


        Payment payment=  new Payment(paymentMethod,pgPaymentId,pgStatus,pgResponseMessage,pgName);



        //for bidirectional
        payment.setOrder(order);
        payment=paymentRepository.save(payment);

        order.setPayment(payment);

        Order savedOrder=orderRepository.save(order);




        //GET ITEMS FROM THE CART INTO THE ORDER ITEMS

        List<CartItem>cartItems=cart.getCartItems();
        if(cartItems.isEmpty()){
             throw  new APIException("Cart is empty");
        }
        List<OrderItem> orderItemList=new ArrayList<>();

        for (CartItem it :cartItems){

            OrderItem orderItem=new OrderItem();
            orderItem.setOrder(savedOrder);
            orderItem.setQuantity(it.getQuantity());
            orderItem.setProduct(it.getProduct());
            orderItem.setDiscount(it.getDiscount());
            orderItem.setOrderedProductPrice(it.getProductPrice());

            orderItemList.add(orderItem);
        }

        orderItemList=orderItemRepository.saveAll(orderItemList);





        //UPDATE PRODUCT STOCK

        cart.getCartItems().forEach(item->{
            Integer quantity=item.getQuantity();
            Product product=item.getProduct();
            product.setQuantity(product.getQuantity()-quantity);
            productRepository.save(product);
        //CLEAR THE CART
            cartService.deleteProductFromCart(cart.getCartId() ,product.getProductId());
        });



        //SEND BACK THE ORDER SUMMARY

      OrderDTO orderDTO=modelMapper.map(order,OrderDTO.class);

      orderItemList.forEach(item->
              orderDTO.getOrderItems().add(modelMapper.map(item,OrderItemDTO.class)));


       orderDTO.setAddressId(addressId);

        return orderDTO;
    }
}
