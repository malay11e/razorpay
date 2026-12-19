package in.osintra.razorpay.merchant.dto.response;

import in.osintra.razorpay.common.enums.Environment;

import java.util.UUID;

public record ApiKeyCreateResponse (
        UUID id,
        String keyId,
        String keySecret,
        Environment environment
){
}
