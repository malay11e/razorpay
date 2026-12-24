package in.osintra.razorpay.payment.gateway;

import in.osintra.razorpay.payment.gateway.dto.PaymentRequest;
import in.osintra.razorpay.payment.gateway.dto.PaymentResult;

import java.util.UUID;

public interface IPaymentAdapter {
    PaymentResult intiate(PaymentRequest request);

    PaymentResult capture(UUID paymentId);
}
