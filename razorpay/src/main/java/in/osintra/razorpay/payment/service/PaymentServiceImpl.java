package in.osintra.razorpay.payment.service;

import in.osintra.razorpay.common.enums.OrderStatus;
import in.osintra.razorpay.common.enums.PaymentStatus;
import in.osintra.razorpay.common.exceptions.BusinessRuleViolationException;
import in.osintra.razorpay.common.exceptions.ResourceNotFoundException;
import in.osintra.razorpay.payment.dto.request.PaymentInitRequest;
import in.osintra.razorpay.payment.dto.response.PaymentResponse;
import in.osintra.razorpay.payment.entity.OrderRecord;
import in.osintra.razorpay.payment.entity.Payment;
import in.osintra.razorpay.payment.gateway.PaymentGatewayRouter;
import in.osintra.razorpay.payment.gateway.dto.PaymentRequest;
import in.osintra.razorpay.payment.repository.IOrderRecordRepository;
import in.osintra.razorpay.payment.repository.IPaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PaymentServiceImpl implements IPaymentService {

    private final IOrderRecordRepository orderRecordRepository;
    private final IPaymentRepository paymentRepository;
    private final PaymentGatewayRouter paymentGatewayRouter;

    @Override
    @Transactional
    public PaymentResponse intiate(UUID merchantId, PaymentInitRequest request) {
        OrderRecord orderRecord = orderRecordRepository.findByIdAndMerchantId(request.orderId(),merchantId)
                .orElseThrow(() -> new ResourceNotFoundException("ORDER_NOT_FOUND", request.orderId()));

        if(orderRecord.getOrderStatus() != OrderStatus.CREATED && orderRecord.getOrderStatus() != OrderStatus.ATTEMPTED) {
            throw new BusinessRuleViolationException("ORDER_NOT_PAYABLE",
                    "Order cannot accept payment in status: " + orderRecord.getOrderStatus());
        }
        orderRecord.setOrderStatus(OrderStatus.ATTEMPTED);
        orderRecord.setAttempts(orderRecord.getAttempts()+1);

        Payment payment = Payment.builder()
                .order(orderRecord)
                .merchant_id(merchantId)
                .amount(orderRecord.getAmount())
                .status(PaymentStatus.CREATED)
                .method(request.method())
                .methodDetails(request.methodDetails())
                .build();

        payment = paymentRepository.save(payment);

        PaymentRequest paymentRequest = new PaymentRequest(payment.getId(), request.orderId(), merchantId,
                orderRecord.getAmount(), request.method(), request.methodDetails());

        paymentGatewayRouter.intiate(paymentRequest);
        return null;
    }
}
