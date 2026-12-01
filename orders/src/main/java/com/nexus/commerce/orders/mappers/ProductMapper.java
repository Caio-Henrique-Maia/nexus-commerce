package com.nexus.commerce.orders.mappers;

import com.nexus.commerce.orders.domain.entity.Product;
import com.nexus.commerce.orders.dto.ProductRequest;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface ProductMapper {
    Product toEntity(ProductRequest productRequest);
}