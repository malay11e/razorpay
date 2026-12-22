package in.osintra.razorpay.payment.gateway.adapter;

import in.osintra.razorpay.payment.gateway.IPaymentAdapter;
import in.osintra.razorpay.payment.gateway.dto.PaymentRequest;
import in.osintra.razorpay.payment.gateway.dto.PaymentResult;

public class NetBankingAdapter implements IPaymentAdapter {
    @Override
    public PaymentResult intiate(PaymentRequest request) {
        return null;
    }
}
