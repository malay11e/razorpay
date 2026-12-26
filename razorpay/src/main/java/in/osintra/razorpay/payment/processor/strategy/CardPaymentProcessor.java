package in.osintra.razorpay.payment.processor.strategy;

import in.osintra.razorpay.common.util.RandomizerUtil;
import in.osintra.razorpay.payment.processor.IPaymentProcessor;
import in.osintra.razorpay.payment.processor.dto.PaymentProcessorRequest;
import in.osintra.razorpay.payment.processor.dto.PaymentProcessorResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class CardPaymentProcessor implements IPaymentProcessor {
    private final String PAN_CARD_DECLINED = "400000000002";
    private final String PAN_CARD_EXPIRED = "400000000002";

    @Override
    public PaymentProcessorResponse charge(PaymentProcessorRequest request) {
        String pan = request.pan();

        if(PAN_CARD_DECLINED.equals(pan)) {
            log.warn("Card Declined");
            return new PaymentProcessorResponse.Failure("CARD_DECLINED",
                    "Card declined by bank");
        }
        if(PAN_CARD_EXPIRED.equals(pan)) {
            log.warn("Pan card expired");
            return new PaymentProcessorResponse.Failure("CARD_EXPIRED",
                    "Card has been expired");
        }
        String processorRef = "UPI_PROCESSOR" + RandomizerUtil.randomBase64(16);

        return new PaymentProcessorResponse.Pending(processorRef);
    }

}
