package in.osintra.razorpay.payment.repository;

import in.osintra.razorpay.common.enums.PaymentStatus;
import in.osintra.razorpay.payment.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface IPaymentRepository extends JpaRepository<Payment, UUID> {
    List<Payment> findByOrder_Id(UUID id);

    Optional<Payment> findByIdAndMerchantId(UUID paymentId, UUID merchantId);

    List<Payment> findByStatusAndCreatedAtBefore(PaymentStatus status, LocalDateTime globalDateTime);
}
