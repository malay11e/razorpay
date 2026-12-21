package in.osintra.razorpay.payment.gateway;

import in.osintra.razorpay.payment.gateway.dto.PaymentRequest;

public interface IPaymentAdapter {
    void intiate(PaymentRequest request);
}
