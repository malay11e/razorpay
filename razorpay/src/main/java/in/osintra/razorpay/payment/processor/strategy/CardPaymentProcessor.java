package in.osintra.razorpay.payment.processor.strategy;

import in.osintra.razorpay.common.util.RandomizerUtil;
import in.osintra.razorpay.payment.processor.IPaymentProcessor;
import in.osintra.razorpay.payment.processor.dto.PaymentProcessorRequest;
import in.osintra.razorpay.payment.processor.dto.PaymentProcessorResponse;

public class CardPaymentProcessor implements IPaymentProcessor {
    @Override
    public PaymentProcessorResponse charge(PaymentProcessorRequest request) {
        final String VPA_CODE_FAIL = "fail@axis";

        String bankCode = request.methodDetails() != null ? request.methodDetails().get("BANK").toString() : null;
        // simulation
        if(VPA_CODE_FAIL.equals(bankCode)) {
            return new PaymentProcessorResponse.Failure("VPA_REJECTED",
                    "Banked rejected the transaction registration");
        }
        String processorRef = "UPI_PROCESSOR" + RandomizerUtil.randomBase64(16);
        String redirectRef = "http://REDIRECT_BANK.com/" + processorRef;

        return new PaymentProcessorResponse.Success(processorRef, redirectRef);
    }

}
