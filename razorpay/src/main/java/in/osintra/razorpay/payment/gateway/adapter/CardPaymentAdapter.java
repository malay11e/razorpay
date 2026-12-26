package in.osintra.razorpay.payment.gateway.adapter;

import in.osintra.razorpay.payment.gateway.IPaymentAdapter;
import in.osintra.razorpay.payment.gateway.dto.PaymentRequest;
import in.osintra.razorpay.payment.gateway.dto.PaymentResult;
import in.osintra.razorpay.payment.processor.dto.PaymentProcessorResponse;
import in.osintra.razorpay.vault.service.IVaultService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class CardPaymentAdapter implements IPaymentAdapter {
    private final IVaultService vaultService;
    @Override
    public PaymentResult intiate(PaymentRequest request) {
        String token = (String) request.methodDetails().get("token");
        PaymentProcessorResponse response = vaultService.charge(request.paymentId(),token, request.amount(),
                request.methodDetails());
        return switch (response){
            case PaymentProcessorResponse.Success success -> new PaymentResult.Success(success.bankReference());
            case PaymentProcessorResponse.Failure failure -> new PaymentResult.Failure(failure.errorCode(), failure.errorDescription());
            case PaymentProcessorResponse.Pending pending -> new PaymentResult.Pending(pending.processorRef());
        };
    }

    @Override
    public PaymentResult capture(UUID paymentId) {

        return null;
    }
}
