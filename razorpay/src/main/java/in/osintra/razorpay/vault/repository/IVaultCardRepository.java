package in.osintra.razorpay.vault.repository;

import in.osintra.razorpay.vault.entity.VaultCard;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface IVaultCardRepository extends JpaRepository<VaultCard,UUID> {
}
