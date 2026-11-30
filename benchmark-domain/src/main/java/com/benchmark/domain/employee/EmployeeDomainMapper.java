package com.benchmark.domain.employee;

import java.util.List;
import org.mapstruct.Mapper;

@Mapper
public interface EmployeeDomainMapper {

    EmployeeModel toModel(EmployeeCreateRequest request);

    EmployeeSummaryDto toSummary(EmployeeModel model);

    EmployeeDetailDto toDetail(EmployeeModel model);

    List<EmployeeSummaryDto> toSummaryList(List<EmployeeModel> models);
}
