package in.osintra.razorpay.merchant.service;

import in.osintra.razorpay.common.exceptions.ResourceNotFoundException;
import in.osintra.razorpay.merchant.dto.request.CreateApiKeyRequest;
import in.osintra.razorpay.merchant.dto.response.ApiKeyCreateResponse;
import in.osintra.razorpay.merchant.entity.ApiKey;
import in.osintra.razorpay.merchant.entity.Merchant;
import in.osintra.razorpay.merchant.repository.IApiKeyRepository;
import in.osintra.razorpay.merchant.repository.IMerchantRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class ApiKeyService implements IApiKeyService {
    private final IMerchantRepository merchantRepository;
    private final IApiKeyRepository apiKeyRepository;
    @Override
    public ApiKeyCreateResponse create(UUID merchantId, CreateApiKeyRequest request) {
        Merchant merchant = merchantRepository.findById(merchantId)
                .orElseThrow(() -> new ResourceNotFoundException("merchant", merchantId));

        String keyId = "rzp_" + request.environment().name().toUpperCase() + "big_random_string";
        String rawSecret = "big_random_secret"; //TODO: replace with cryptographic random hex
        ApiKey apiKey = ApiKey.builder()
                .merchant(merchant)
                .keyId(keyId)
                .keySecretHash(rawSecret) //TODO: encode with BCryptPasswordEncoder;
                .environment(request.environment())
                .build();
        apiKey = apiKeyRepository.save(apiKey);

        return new ApiKeyCreateResponse(apiKey.getId(), apiKey.getKeyId(),
                apiKey.getKeySecretHash(), apiKey.getEnvironment());
    }
}
