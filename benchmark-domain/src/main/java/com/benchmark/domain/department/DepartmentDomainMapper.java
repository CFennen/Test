package com.benchmark.domain.department;

import java.util.List;
import org.mapstruct.Mapper;

@Mapper
public interface DepartmentDomainMapper {

    DepartmentModel toModel(DepartmentCreateRequest request);

    DepartmentSummaryDto toSummary(DepartmentModel model);

    DepartmentDetailDto toDetail(DepartmentModel model);

    List<DepartmentSummaryDto> toSummaryList(List<DepartmentModel> models);
}
