package in.osintra.razorpay.payment.gateway.adapter;

import in.osintra.razorpay.payment.gateway.IPaymentAdapter;
import in.osintra.razorpay.payment.gateway.dto.PaymentRequest;
import in.osintra.razorpay.payment.gateway.dto.PaymentResult;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class CardPaymentAdapter implements IPaymentAdapter {
    @Override
    public PaymentResult intiate(PaymentRequest request) {
        return null;
    }

    @Override
    public PaymentResult capture(UUID paymentId) {
        return null;
    }
}
