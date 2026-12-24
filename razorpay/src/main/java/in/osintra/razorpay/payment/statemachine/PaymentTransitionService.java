package in.osintra.razorpay.payment.statemachine;

import in.osintra.razorpay.common.enums.PaymentActor;
import in.osintra.razorpay.common.enums.PaymentEvent;
import in.osintra.razorpay.common.enums.PaymentStatus;
import in.osintra.razorpay.payment.entity.Payment;
import in.osintra.razorpay.payment.entity.PaymentTransitionLog;
import in.osintra.razorpay.payment.repository.IPaymentTransitionLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class PaymentTransitionService {
    private final IPaymentTransitionLogRepository paymentTransitionLogRepository;
    private final PaymentStateMachine paymentStateMachine;

    public PaymentStatus apply(Payment payment, PaymentEvent event) {
        PaymentStatus next = paymentStateMachine.transition(payment.getStatus(), event);
        PaymentTransitionLog paymentTransitionLog = PaymentTransitionLog.builder()
                .payment(payment)
                .fromStatus(payment.getStatus())
                .event(event)
                .toStatus(next)
                .actor(PaymentActor.SYSTEM) // TODO: fetch  merchant context to identify actor
                .occurredAt(LocalDateTime.now())
                .build();
        paymentTransitionLogRepository.save(paymentTransitionLog);
        return next;
    }
}
