package in.osintra.razorpay.payment.service;

import in.osintra.razorpay.common.enums.OrderStatus;
import in.osintra.razorpay.common.exceptions.DuplicateResourceException;
import in.osintra.razorpay.payment.dto.request.CreateOrderRequest;
import in.osintra.razorpay.payment.dto.response.OrderResponse;
import in.osintra.razorpay.payment.entity.OrderRecord;
import in.osintra.razorpay.payment.repository.IOrderRecordRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class IOrderServiceImpl implements IOrderService {
    private final IOrderRecordRepository orderRecordRepository;
    @Value("${payment.order.default-order-expiry-minutes:30}")
    private int defaultExpiryMinutes;
    @Override
    public OrderResponse create(UUID merchantId, CreateOrderRequest createOrderRequest) {

        if(createOrderRequest.receipt() != null &&
                orderRecordRepository.existsByMerchantIdAndReceipt(createOrderRequest.receipt())) {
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
}
