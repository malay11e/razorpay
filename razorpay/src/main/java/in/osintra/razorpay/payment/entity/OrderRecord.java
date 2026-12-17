package in.osintra.razorpay.payment.entity;

import in.osintra.razorpay.common.entity.Money;
import in.osintra.razorpay.common.enums.OrderStatus;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(schema = "public", name= "order_record")
public class OrderRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @Column(name = "merchant_id", nullable = false)
    private UUID merchantId;
    @Embedded
    private Money amount;

    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    private OrderStatus orderStatus;
    private Integer attempts;

    @JdbcTypeCode((SqlTypes.JSON))
    @Column(columnDefinition = "jsonb")
    private Map<String, Object> notes;
    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;

}
