package in.osintra.razorpay.payment.config;

import in.osintra.razorpay.common.enums.PaymentMethod;
import in.osintra.razorpay.payment.processor.IPaymentProcessor;
import in.osintra.razorpay.payment.processor.strategy.CardPaymentProcessor;
import in.osintra.razorpay.payment.processor.strategy.NetBankingPaymentProcessor;
import in.osintra.razorpay.payment.processor.strategy.UpiPaymentProcessor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

@Configuration
public class PaymentProcessorConfig {
    @Bean
    public Map<PaymentMethod, IPaymentProcessor> paymentProcessorMap() {
        return Map.of(
                PaymentMethod.CARD, new CardPaymentProcessor(),
                PaymentMethod.UPI, new UpiPaymentProcessor(),
                PaymentMethod.NETBANKING, new NetBankingPaymentProcessor()
        );
    }
}
