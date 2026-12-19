package in.osintra.razorpay.merchant.dto.request;

import in.osintra.razorpay.common.enums.Environment;

import java.util.UUID;

public record CreateApiKeyRequest(
        Environment environment
) {
}
