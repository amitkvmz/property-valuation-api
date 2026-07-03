package com.valuation.portal.mapper;

import com.valuation.portal.dto.CustomerRequest;
import com.valuation.portal.entity.Customer;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface CustomerMapper {
    Customer toEntity(CustomerRequest request);

    CustomerRequest toDto(Customer customer);
}
