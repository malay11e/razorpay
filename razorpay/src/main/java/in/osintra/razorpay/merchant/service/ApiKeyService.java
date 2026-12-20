package in.osintra.razorpay.merchant.service;

import in.osintra.razorpay.common.exceptions.ResourceNotFoundException;
import in.osintra.razorpay.common.util.RandomizerUtil;
import in.osintra.razorpay.merchant.dto.request.CreateApiKeyRequest;
import in.osintra.razorpay.merchant.dto.response.ApiKeyCreateResponse;
import in.osintra.razorpay.merchant.dto.response.ApiKeyResponse;
import in.osintra.razorpay.merchant.entity.ApiKey;
import in.osintra.razorpay.merchant.entity.Merchant;
import in.osintra.razorpay.merchant.repository.IApiKeyRepository;
import in.osintra.razorpay.merchant.repository.IMerchantRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ApiKeyService implements IApiKeyService {
    private final IMerchantRepository merchantRepository;
    private final IApiKeyRepository apiKeyRepository;


    @Override
    @Transactional
    public ApiKeyCreateResponse create(UUID merchantId, CreateApiKeyRequest request) {
        Merchant merchant = merchantRepository.findById(merchantId)
                .orElseThrow(() -> new ResourceNotFoundException("merchant", merchantId));

        String keyId = "rzp_" + request.environment().name().toUpperCase() + RandomizerUtil.randomBase64(24);
        String rawSecret = RandomizerUtil.randomBase64(40); //TODO: replace with cryptographic random hex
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

    @Override
    public List<ApiKeyResponse> listByMerchant(UUID merchantId) {
        return apiKeyRepository.findByMerchant_Id(merchantId).stream()
                .map(apikey -> new ApiKeyResponse(
                        apikey.id(),apikey.keyId(), apikey.environment(),apikey.enabled(), apikey.lastUsedAt(),
                        apikey.createdAt())).toList();
    }

    @Override
    @Transactional
    public void revoke(UUID merchantId, UUID keyId) {
        Optional<ApiKey> apiKey = apiKeyRepository.findByMerchant_IdAndKeyId(merchantId, keyId);
        if(apiKey.isEmpty()) {
            throw new ResourceNotFoundException("apikey",keyId);
        }
        apiKey.get().setEnabled(false);
        apiKeyRepository.save(apiKey.get());
    }

    @Override
    public ApiKeyCreateResponse rotateKey(UUID merchantId, UUID keyId) {
        ApiKey apiKey = apiKeyRepository.findByMerchant_IdAndKeyId(merchantId, keyId)
                .orElseThrow(() -> new ResourceNotFoundException("apikey", keyId));
        String rawSecret = RandomizerUtil.randomBase64(40);
        apiKey.setPreviousKeySecretHashl(apiKey.getKeySecretHash());
        apiKey.setKeySecretHash(rawSecret); //TODO: encode with BCryptPassWordEncoder
        apiKey.setRotatedAt(LocalDateTime.now());
        apiKey.setGracePeriodExpiresAt(LocalDateTime.now().plusHours(24));
        apiKey = apiKeyRepository.save(apiKey);
        return new ApiKeyCreateResponse(apiKey.getId(), apiKey.getKeyId(), apiKey.getKeySecretHash(),
                apiKey.getEnvironment());
    }

}
