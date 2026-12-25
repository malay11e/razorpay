package in.osintra.razorpay.vault.service;

import in.osintra.razorpay.vault.dto.request.TokenizeRequest;
import in.osintra.razorpay.vault.dto.response.TokenizeResponse;
import jakarta.validation.Valid;

import java.util.UUID;

public interface IVaultService {
    TokenizeResponse tokenize(@Valid TokenizeRequest request, UUID merchantId);
}
