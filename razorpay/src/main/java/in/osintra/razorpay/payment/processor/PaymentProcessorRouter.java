package in.osintra.razorpay.payment.processor;

import in.osintra.razorpay.common.enums.PaymentMethod;
import in.osintra.razorpay.payment.config.PaymentProcessorConfig;
import in.osintra.razorpay.payment.processor.dto.PaymentProcessorRequest;
import in.osintra.razorpay.payment.processor.dto.PaymentProcessorResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@RequiredArgsConstructor
public class PaymentProcessorRouter {
    private Map<PaymentMethod, IPaymentProcessor> paymentProcessorMap;
    public PaymentProcessorResponse charge(PaymentProcessorRequest request) {
        IPaymentProcessor processor = paymentProcessorMap.get(request.method());
        if(processor == null) throw new IllegalArgumentException("No payment processor register for the method: " + request.method());
        return processor.charge(request);
    }
}
