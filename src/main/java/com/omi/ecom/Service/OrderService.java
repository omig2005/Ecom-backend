package com.omi.ecom.Service;

import com.omi.ecom.Payload.OrderDTO;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

@Service
public interface OrderService {
    @Transactional
    OrderDTO placeOrder(String emailId, Long addressId, String pgName, String pgPaymentId, String paymentMethod, String pgStatus, String pgResponseMessage);
}
