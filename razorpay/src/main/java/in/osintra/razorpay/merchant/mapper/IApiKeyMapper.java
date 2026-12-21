package in.osintra.razorpay.merchant.mapper;


import in.osintra.razorpay.merchant.dto.response.ApiKeyCreateResponse;
import in.osintra.razorpay.merchant.dto.response.ApiKeyResponse;
import in.osintra.razorpay.merchant.entity.ApiKey;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface IApiKeyMapper {
    ApiKeyCreateResponse toCreateResponse(ApiKey apiKey);
    List<ApiKeyResponse> toResponseList(List<ApiKey> apiKeyList);
}
