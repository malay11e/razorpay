package in.osintra.razorpay.payment.processor.strategy;

import in.osintra.razorpay.payment.processor.IPaymentProcessor;
import in.osintra.razorpay.payment.processor.dto.PaymentProcessorRequest;
import in.osintra.razorpay.payment.processor.dto.PaymentProcessorResponse;

public class NetBankingPaymentProcessor implements IPaymentProcessor {
    @Override
    public PaymentProcessorResponse charge(PaymentProcessorRequest request) {
        //call third party api
        return null;
    }
}
