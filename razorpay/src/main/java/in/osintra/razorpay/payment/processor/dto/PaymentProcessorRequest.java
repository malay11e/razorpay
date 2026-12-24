package in.osintra.razorpay.payment.processor.dto;

import in.osintra.razorpay.common.entity.Money;
import in.osintra.razorpay.common.enums.PaymentMethod;

import java.util.Map;
import java.util.UUID;

public record PaymentProcessorRequest(
        UUID processingId,
        UUID paymentId,
        PaymentMethod method,
        Money amount,
        String pan,
        String expiry,
        Map<String, Object> methodDetails
) {
    public static PaymentProcessorRequest card(UUID paymentId,String pan, String expiry, Money amount, Map<String,Object> methodDetails) {
        return new PaymentProcessorRequest(UUID.randomUUID(),paymentId, PaymentMethod.CARD, amount,pan, expiry, methodDetails);
    }

    public static PaymentProcessorRequest nonCard(UUID paymentId,PaymentMethod method, Money amount, Map<String,Object> methodDetails) {
        return new PaymentProcessorRequest(UUID.randomUUID(),paymentId, PaymentMethod.CARD, amount,null, null, methodDetails);
    }
}

