package in.osintra.razorpay.payment.service;

import in.osintra.razorpay.common.enums.OrderStatus;
import in.osintra.razorpay.common.exceptions.BusinessRuleViolationException;
import in.osintra.razorpay.common.exceptions.DuplicateResourceException;
import in.osintra.razorpay.common.exceptions.ResourceNotFoundException;
import in.osintra.razorpay.payment.dto.request.CreateOrderRequest;
import in.osintra.razorpay.payment.dto.response.OrderResponse;
import in.osintra.razorpay.payment.dto.response.PaymentResponse;
import in.osintra.razorpay.payment.entity.OrderRecord;
import in.osintra.razorpay.payment.entity.Payment;
import in.osintra.razorpay.payment.repository.IOrderRecordRepository;
import in.osintra.razorpay.payment.repository.IPaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class OrderServiceImpl implements IOrderService {
    private final IOrderRecordRepository orderRecordRepository;
    private final IPaymentRepository paymentRepository;
    @Value("${payment.order.default-order-expiry-minutes:30}")
    private int defaultExpiryMinutes;
    @Override
    @Transactional
    public OrderResponse create(UUID merchantId, CreateOrderRequest createOrderRequest) {

        if(createOrderRequest.receipt() != null &&
                orderRecordRepository.existsByMerchantIdAndReceipt(merchantId, createOrderRequest.receipt())) {
            throw new DuplicateResourceException("ORDER_RECEIPT_DUPLICATE",
                    "Order with receipt already exists " + createOrderRequest.receipt());
        }
        OrderRecord orderRecord = OrderRecord.builder()
                .receipt(createOrderRequest.receipt())
                .amount(createOrderRequest.amount())
                .notes(createOrderRequest.notes())
                .merchantId(merchantId)
                .orderStatus(OrderStatus.CREATED)
                .expiresAt(createOrderRequest.expiresAt() != null ? createOrderRequest.expiresAt() :
                        LocalDateTime.now().plusMinutes(defaultExpiryMinutes))
                .build();
        return new OrderResponse(orderRecord.getId(), orderRecord.getMerchantId(), orderRecord.getReceipt(), orderRecord.getAmount(),
                orderRecord.getOrderStatus(), orderRecord.getAttempts(), orderRecord.getNotes(), orderRecord.getExpiresAt(), null);
    }

    @Override
    public OrderResponse getById(UUID merchantId, UUID orderId) {
        OrderRecord orderRecord = orderRecordRepository.findByIdAndMerchantId(orderId, merchantId)
                .orElseThrow(() -> new ResourceNotFoundException("ORDER_NOT_FOUND",orderId));

        return new OrderResponse(orderRecord.getId(), orderRecord.getMerchantId(), orderRecord.getReceipt(),
                orderRecord.getAmount(), orderRecord.getOrderStatus(), orderRecord.getAttempts(),
                orderRecord.getNotes(), orderRecord.getExpiresAt(), null);
    }

    @Override
    @Transactional
    public OrderResponse cancel(UUID merchantId, UUID orderId) {
        OrderRecord orderRecord = orderRecordRepository.findByIdAndMerchantId(orderId, merchantId)
                .orElseThrow(() -> new ResourceNotFoundException("ORDER_NOT_FOUND",orderId));
        if(orderRecord.getOrderStatus() == OrderStatus.CANCELLED || orderRecord.getOrderStatus() == OrderStatus.PAID) {
            throw new BusinessRuleViolationException("ORDER_CANNOT_CANCEL", "cannot cancel order with status: " + orderRecord.getOrderStatus().name());
        }
        orderRecord.setOrderStatus(OrderStatus.CANCELLED);
        orderRecord = orderRecordRepository.save(orderRecord);

        return new OrderResponse(orderRecord.getId(), orderRecord.getMerchantId(), orderRecord.getReceipt(), orderRecord.getAmount(),
                orderRecord.getOrderStatus(), orderRecord.getAttempts(), orderRecord.getNotes(), orderRecord.getExpiresAt(), null);
    }

    @Override
    public List<PaymentResponse> listPayments(UUID merchantId, UUID orderId) {
        OrderRecord orderRecord = orderRecordRepository.findByIdAndMerchantId(orderId, merchantId)
                .orElseThrow(() -> new ResourceNotFoundException("ORDER_NOT_FOUND",orderId));
        List<PaymentResponse> paymentList = paymentRepository.findByOrder_Id(orderRecord.getId()).stream()
                .map(payment -> new PaymentResponse(payment.getId(), payment.getOrder().getId(), payment.getMerchant_id(),
                        payment.getAmount(), payment.getStatus(), payment.getMethod(), payment.getMethodDetails(),
                        null, null, payment.getBankReference(), payment.getErrorCode(), payment.getErrorDescription(),
                        null, payment.getCapturedAt(), null))
                .toList();
        return paymentList;
    }
}
