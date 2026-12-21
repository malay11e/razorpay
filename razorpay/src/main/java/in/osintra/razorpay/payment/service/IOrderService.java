package in.osintra.razorpay.payment.service;

import in.osintra.razorpay.payment.dto.request.CreateOrderRequest;
import in.osintra.razorpay.payment.dto.response.OrderResponse;
import in.osintra.razorpay.payment.dto.response.PaymentResponse;

import java.util.List;
import java.util.UUID;

public interface IOrderService {
    OrderResponse create(UUID merchantId, CreateOrderRequest createOrderRequest);
    OrderResponse getById(UUID merchantId, UUID orderId);
    OrderResponse cancel(UUID merchantId, UUID orderId);
    List<PaymentResponse> listPayments(UUID merchantId, UUID orderId);
}
