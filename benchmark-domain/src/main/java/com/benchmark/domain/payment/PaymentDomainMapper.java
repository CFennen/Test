package com.benchmark.domain.payment;

import java.util.List;
import org.mapstruct.Mapper;

@Mapper
public interface PaymentDomainMapper {

    PaymentModel toModel(PaymentCreateRequest request);

    PaymentSummaryDto toSummary(PaymentModel model);

    PaymentDetailDto toDetail(PaymentModel model);

    List<PaymentSummaryDto> toSummaryList(List<PaymentModel> models);
}
