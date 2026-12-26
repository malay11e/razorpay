package in.osintra.razorpay.payment.simulator;

import in.osintra.razorpay.common.enums.PaymentStatus;
import in.osintra.razorpay.payment.config.SimulatorConfig;
import in.osintra.razorpay.payment.entity.Payment;
import in.osintra.razorpay.payment.repository.IPaymentRepository;
import in.osintra.razorpay.payment.service.IPaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@RequiredArgsConstructor
@Slf4j
@Component
public class BankCallBackSimulator {
    private final IPaymentRepository paymentRepository;
    private final IPaymentService paymentService;
    private final SimulatorConfig simulatorConfig;


    @Scheduled(fixedDelayString = "${payment.simulator.poll-interval-ms:5000}")
    public void processCallbacks() {
        LocalDateTime globalDateTime = LocalDateTime.now().minusSeconds(1);
        List<Payment>  paymentList = paymentRepository
                .findByStatusAndCreatedAtBefore(PaymentStatus.AUTHORIZING, globalDateTime);
        if(paymentList.isEmpty()) return;

        for (Payment payment: paymentList) {
            simulateCallBack(payment);
        }

    }

    private void simulateCallBack(Payment payment) {

    }
}
