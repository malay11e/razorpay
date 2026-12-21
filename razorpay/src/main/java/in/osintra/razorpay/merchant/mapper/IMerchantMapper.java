package in.osintra.razorpay.merchant.mapper;


import in.osintra.razorpay.merchant.dto.request.MerchantSignUpRequest;
import in.osintra.razorpay.merchant.dto.response.MerchantResponse;
import in.osintra.razorpay.merchant.entity.Merchant;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface IMerchantMapper {
    Merchant toEntityFromMerchantSignUpRequest(MerchantSignUpRequest merchantSignUpRequest);

    MerchantResponse toResponse(Merchant merchant);
}
