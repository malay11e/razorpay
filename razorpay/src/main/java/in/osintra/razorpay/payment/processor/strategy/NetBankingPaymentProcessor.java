package in.osintra.razorpay.payment.processor.strategy;

import in.osintra.razorpay.common.util.RandomizerUtil;
import in.osintra.razorpay.payment.processor.IPaymentProcessor;
import in.osintra.razorpay.payment.processor.dto.PaymentProcessorRequest;
import in.osintra.razorpay.payment.processor.dto.PaymentProcessorResponse;

public class NetBankingPaymentProcessor implements IPaymentProcessor {

    @Override
    public PaymentProcessorResponse charge(PaymentProcessorRequest request) {
        final String BANK_CODE_FAIL = "BANK_CODE_FAIL";

        String bankCode = request.methodDetails() != null ? request.methodDetails().get("BANK").toString() : null;
        // simulation
        if(BANK_CODE_FAIL.equals(bankCode)) {
            return new PaymentProcessorResponse.Failure("BANK_REJECTED", "Banked rejected the transaction registration");
        }
        String processorRef = "NBK_PROCESSOR" + RandomizerUtil.randomBase64(16);
        String redirectRef = "http://REDIRECT_BANK.com/" + processorRef;

        return new PaymentProcessorResponse.Success(processorRef, redirectRef);
    }
}
