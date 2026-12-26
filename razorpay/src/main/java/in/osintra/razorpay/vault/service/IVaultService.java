package in.osintra.razorpay.vault.service;

import in.osintra.razorpay.common.entity.Money;
import in.osintra.razorpay.payment.processor.dto.PaymentProcessorResponse;
import in.osintra.razorpay.vault.dto.request.TokenizeRequest;
import in.osintra.razorpay.vault.dto.response.TokenizeResponse;
import jakarta.validation.Valid;

import java.util.Map;
import java.util.UUID;

public interface IVaultService {
    TokenizeResponse tokenize(@Valid TokenizeRequest request, UUID merchantId);

    PaymentProcessorResponse charge(UUID paymentId, String token, Money amount, Map<String, Object> methodDetails);
}
