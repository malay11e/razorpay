package in.osintra.razorpay.merchant.service;

import in.osintra.razorpay.merchant.dto.request.CreateApiKeyRequest;
import in.osintra.razorpay.merchant.dto.response.ApiKeyCreateResponse;
import in.osintra.razorpay.merchant.dto.response.ApiKeyResponse;

import java.util.List;
import java.util.UUID;

public interface IApiKeyService {
    ApiKeyCreateResponse create(UUID merchantId, CreateApiKeyRequest request);

    List<ApiKeyResponse> listByMerchant(UUID merchantId);

    void revoke(UUID merchantId, UUID keyId);

    ApiKeyCreateResponse rotateKey(UUID merchantId, UUID keyId);
}
