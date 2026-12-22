package in.osintra.razorpay.payment.processor.dto;

import in.osintra.razorpay.common.entity.Money;
import in.osintra.razorpay.common.enums.PaymentMethod;

import java.util.Map;

public record PaymentProcessorRequest(
        PaymentMethod method,
        Money amount,
        Map<String, Object> methodDetails
) {
}

