package in.osintra.razorpay.merchant.entity;

import in.osintra.razorpay.common.entity.BaseEntity;
import in.osintra.razorpay.common.enums.UserRole;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "app_user",
        indexes = {
            @Index(name = "idx_app_user_merchant_id", columnList = "merchant_id")
})
public class AppUser extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "merchant_id", nullable = false)
    private Merchant merchant;
    @Column(unique = true)
    private String email;
    @Column(nullable = false)
    private String passwordHash;

    @Column(nullable = false)
    private UserRole role;
}
