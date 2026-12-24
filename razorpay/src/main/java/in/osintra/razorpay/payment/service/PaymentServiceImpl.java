package in.osintra.razorpay.payment.service;

import in.osintra.razorpay.common.enums.OrderStatus;
import in.osintra.razorpay.common.enums.PaymentEvent;
import in.osintra.razorpay.common.enums.PaymentStatus;
import in.osintra.razorpay.common.exceptions.BusinessRuleViolationException;
import in.osintra.razorpay.common.exceptions.ResourceNotFoundException;
import in.osintra.razorpay.payment.dto.request.PaymentInitRequest;
import in.osintra.razorpay.payment.dto.response.PaymentResponse;
import in.osintra.razorpay.payment.entity.OrderRecord;
import in.osintra.razorpay.payment.entity.Payment;
import in.osintra.razorpay.payment.gateway.PaymentGatewayRouter;
import in.osintra.razorpay.payment.gateway.dto.PaymentRequest;
import in.osintra.razorpay.payment.gateway.dto.PaymentResult;
import in.osintra.razorpay.payment.mapper.IPaymentMapper;
import in.osintra.razorpay.payment.repository.IOrderRecordRepository;
import in.osintra.razorpay.payment.repository.IPaymentRepository;
import in.osintra.razorpay.payment.statemachine.PaymentTransitionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PaymentServiceImpl implements IPaymentService {

    private final IOrderRecordRepository orderRecordRepository;
    private final IPaymentRepository paymentRepository;
    private final PaymentGatewayRouter paymentGatewayRouter;
    private final IPaymentMapper paymentMapper;
    private final PaymentTransitionService paymentTransitionService;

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

        PaymentResult paymentResult = paymentGatewayRouter.intiate(paymentRequest);
        switch (paymentResult) {
            case PaymentResult.Pending pending -> {
                payment.setProcessorReference(pending.registrationRef());
            }
            case PaymentResult.Failure(String errorCode, String errorDescription) -> {
                paymentTransitionService.apply(payment, PaymentEvent.AUTHORIZE_FAIL);
                payment.setErrorCode(errorCode);
                payment.setErrorDescription(errorDescription);
            }
            case PaymentResult.Success success->  {
                payment.setBankReference(success.bankReference());
            }
        }
        payment = paymentRepository.save(payment);
        orderRecord = orderRecordRepository.save(orderRecord);
        return paymentMapper.toResponse(payment);
    }

    @Override
    public PaymentResponse capture(UUID merchantId, UUID paymentId) {
        Payment payment = paymentRepository.findByIdAndMerchantId(paymentId, merchantId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment", paymentId));
        paymentTransitionService.apply(payment, PaymentEvent.CAPTURE_REQUEST);
        PaymentResult paymentResult = paymentGatewayRouter.capture(payment.getMethod(), paymentId);
        if(paymentResult instanceof PaymentResult.Success success) {
            paymentTransitionService.apply(payment, PaymentEvent.CAPTURE_SUCCESS);
            payment.setCapturedAt(LocalDateTime.now());
            log.info("Payment caputred, paymentId: {}", paymentId);
        } else if (paymentResult instanceof PaymentResult.Failure failure) {
            paymentTransitionService.apply(payment, PaymentEvent.CAPTURE_FAIL);
            payment.setErrorCode(failure.errorCode());
            payment.setErrorDescription(failure.errorDescription());
            log.info("Payment caputre failed, paymentId: {}", paymentId);
        }
        payment = paymentRepository.save(payment);
        return paymentMapper.toResponse(payment);
    }
}
