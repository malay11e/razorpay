package in.osintra.razorpay.payment.gateway;

import in.osintra.razorpay.common.enums.PaymentMethod;
import in.osintra.razorpay.payment.gateway.dto.PaymentRequest;
import in.osintra.razorpay.payment.gateway.dto.PaymentResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import java.util.Map;

@Component
@RequiredArgsConstructor
public class PaymentGatewayRouter {
    private final Map<PaymentMethod, IPaymentAdapter> paymentAdapterMap;

    public PaymentResult intiate(PaymentRequest request) {
        IPaymentAdapter adapter = paymentAdapterMap.get(request.method());
       return adapter.intiate(request);
    }
}
