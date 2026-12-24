package in.osintra.razorpay.payment.service;

import in.osintra.razorpay.payment.dto.request.PaymentInitRequest;
import in.osintra.razorpay.payment.dto.response.PaymentResponse;

import java.util.UUID;

public interface IPaymentService {
    PaymentResponse intiate(UUID merchantId, PaymentInitRequest requestDto);

    PaymentResponse capture(UUID merchantId, UUID paymentId);
}
