package in.osintra.razorpay.payment.processor;

import in.osintra.razorpay.payment.processor.dto.PaymentProcessorRequest;
import in.osintra.razorpay.payment.processor.dto.PaymentProcessorResponse;

public interface IPaymentProcessor {
    PaymentProcessorResponse charge(PaymentProcessorRequest request);
}
