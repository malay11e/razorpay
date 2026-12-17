package in.osintra.razorpay.operations.entity;

import jakarta.persistence.Embeddable;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.UUID;

@Embeddable
@EqualsAndHashCode
public class SettlementPaymentId implements Serializable {
    private UUID settlementId;
    private UUID paymentId;
}
