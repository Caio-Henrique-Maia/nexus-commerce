package com.nexus.commerce.mappers;

import com.nexus.commerce.domain.entity.Product;
import com.nexus.commerce.dto.ProductRequest;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface ProductMapper {
    Product toEntity(ProductRequest productRequest);
}