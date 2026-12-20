package in.osintra.razorpay.payment.service;

import in.osintra.razorpay.payment.dto.request.CreateOrderRequest;
import in.osintra.razorpay.payment.dto.response.OrderResponse;

import java.util.UUID;

public interface IOrderService {
    OrderResponse create(UUID merchantId, CreateOrderRequest createOrderRequest);
}
