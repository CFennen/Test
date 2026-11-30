package com.benchmark.domain.customer;

import java.util.List;
import org.mapstruct.Mapper;

@Mapper
public interface CustomerDomainMapper {

    CustomerModel toModel(CustomerCreateRequest request);

    CustomerSummaryDto toSummary(CustomerModel model);

    CustomerDetailDto toDetail(CustomerModel model);

    List<CustomerSummaryDto> toSummaryList(List<CustomerModel> models);
}
