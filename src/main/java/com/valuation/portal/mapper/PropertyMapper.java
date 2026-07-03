package com.valuation.portal.mapper;

import com.valuation.portal.dto.PropertyRequest;
import com.valuation.portal.entity.Property;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface PropertyMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "customer", ignore = true)
    Property toEntity(PropertyRequest request);

    PropertyRequest toDto(Property property);
}
