package com.omi.ecom.Controller;


import com.omi.ecom.Payload.OrderDTO;
import com.omi.ecom.Payload.OrderRequestDTO;
import com.omi.ecom.Service.OrderService;
import com.omi.ecom.Util.AuthUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private AuthUtil authUtil;


    @PostMapping("/order/users/payments/{paymentMethod}")
    public ResponseEntity<OrderDTO> orderProduct(@PathVariable  String paymentMethod , @RequestBody OrderRequestDTO orderRequestDTO){

        String emailId =authUtil.loggedInEmail();
        OrderDTO orderDTO= orderService.placeOrder(emailId
                ,orderRequestDTO.getAddressId()
                ,orderRequestDTO.getPgName()
                ,orderRequestDTO.getPgPaymentId()
                ,paymentMethod
                ,orderRequestDTO.getPgStatus()
                ,orderRequestDTO.getPgResponseMessage());
      return new ResponseEntity<>(orderDTO, HttpStatus.CREATED);
    }
}
