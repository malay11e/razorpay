package in.osintra.razorpay.merchant.service;

import in.osintra.razorpay.merchant.dto.request.CreateApiKeyRequest;
import in.osintra.razorpay.merchant.dto.response.ApiKeyCreateResponse;

import java.util.UUID;

public interface IApiKeyService {
    ApiKeyCreateResponse create(UUID merchantId, CreateApiKeyRequest request);
}
