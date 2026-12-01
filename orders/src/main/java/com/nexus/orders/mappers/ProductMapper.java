package com.nexus.orders.mappers;

import com.nexus.orders.domain.entity.Product;
import com.nexus.orders.dto.ProductRequest;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface ProductMapper {
    Product toEntity(ProductRequest productRequest);
}