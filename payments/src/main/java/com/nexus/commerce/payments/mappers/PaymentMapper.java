package com.nexus.commerce.payments.mappers;

import com.nexus.commerce.payments.domain.entity.Payment;
import com.nexus.commerce.payments.dto.PaymentRequest;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface PaymentMapper {
    Payment toEntity(PaymentRequest paymentRequest);
}