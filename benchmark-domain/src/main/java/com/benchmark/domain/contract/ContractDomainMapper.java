package com.benchmark.domain.contract;

import java.util.List;
import org.mapstruct.Mapper;

@Mapper
public interface ContractDomainMapper {

    ContractModel toModel(ContractCreateRequest request);

    ContractSummaryDto toSummary(ContractModel model);

    ContractDetailDto toDetail(ContractModel model);

    List<ContractSummaryDto> toSummaryList(List<ContractModel> models);
}
