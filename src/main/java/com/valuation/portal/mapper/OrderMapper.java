package com.valuation.portal.mapper;

import com.valuation.portal.dto.OrderResponse;
import com.valuation.portal.entity.ValuationOrder;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = {CustomerMapper.class, PropertyMapper.class})
public interface OrderMapper {
    OrderResponse toDto(ValuationOrder order);
}
