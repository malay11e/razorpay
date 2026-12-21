package in.osintra.razorpay.payment;

import in.osintra.razorpay.common.enums.PaymentMethod;
import in.osintra.razorpay.payment.entity.Payment;
import in.osintra.razorpay.payment.gateway.IPaymentAdapter;
import in.osintra.razorpay.payment.gateway.adapter.CardPaymentAdapter;
import in.osintra.razorpay.payment.gateway.adapter.NetBankingAdapter;
import in.osintra.razorpay.payment.gateway.adapter.UpiPaymentAdapter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

@Configuration
public class PaymentAdapterConfig {
    @Bean
    public Map<PaymentMethod, IPaymentAdapter> paymentAdapterMap() {
        return Map.of(
                PaymentMethod.CARD, new CardPaymentAdapter(),
                PaymentMethod.NETBANKING, new NetBankingAdapter(),
                PaymentMethod.UPI, new UpiPaymentAdapter()
        );
    }
}
