package in.osintra.razorpay.payment.config;

import in.osintra.razorpay.common.enums.PaymentMethod;
import in.osintra.razorpay.payment.gateway.IPaymentAdapter;
import in.osintra.razorpay.payment.gateway.adapter.CardPaymentAdapter;
import in.osintra.razorpay.payment.gateway.adapter.NetBankingAdapter;
import in.osintra.razorpay.payment.gateway.adapter.UpiPaymentAdapter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;


@Configuration
@RequiredArgsConstructor
public class PaymentAdapterConfig {
    private final CardPaymentAdapter cardPaymentAdapter;
    private final NetBankingAdapter netBankingAdapter;
    private final UpiPaymentAdapter upiPaymentAdapter;

    @Bean
    public Map<PaymentMethod, IPaymentAdapter> paymentAdapterMap() {
        return Map.of(
                PaymentMethod.CARD, cardPaymentAdapter,
                PaymentMethod.NETBANKING, netBankingAdapter,
                PaymentMethod.UPI, upiPaymentAdapter
        );
    }
}
