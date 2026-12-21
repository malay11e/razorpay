package in.osintra.razorpay.payment.mapper;

import in.osintra.razorpay.payment.dto.response.OrderResponse;
import in.osintra.razorpay.payment.entity.OrderRecord;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface IOrderMapper {
    OrderResponse toResponse(OrderRecord orderRecord);
}
