package in.osintra.razorpay.merchant.repository;

import in.osintra.razorpay.merchant.entity.ApiKey;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface IApiKeyRepository extends JpaRepository<ApiKey, UUID> {
}
