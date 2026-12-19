package in.osintra.razorpay.merchant.service;

import in.osintra.razorpay.merchant.dto.request.MerchantSignUpRequest;
import in.osintra.razorpay.merchant.dto.response.MerchantResponse;
import jakarta.validation.Valid;

public interface IAuthService {
    MerchantResponse signup(@Valid MerchantSignUpRequest request);
}
