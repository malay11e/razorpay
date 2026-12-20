package in.osintra.razorpay.merchant.repository;

import in.osintra.razorpay.merchant.dto.response.ApiKeyResponse;
import in.osintra.razorpay.merchant.entity.ApiKey;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface IApiKeyRepository extends JpaRepository<ApiKey, UUID> {
    List<ApiKeyResponse> findByMerchant_Id(UUID merchantId);

    Optional<ApiKey> findByMerchant_IdAndKeyId(UUID merchantId, UUID keyId);
}
