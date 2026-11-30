package com.benchmark.persistence.employee;

import com.benchmark.domain.employee.EmployeeModel;
import java.util.List;
import org.mapstruct.Mapper;

@Mapper
public interface EmployeeEntityMapper {

    EmployeeEntity toEntity(EmployeeModel model);

    EmployeeModel toModel(EmployeeEntity entity);

    List<EmployeeModel> toModels(List<EmployeeEntity> entities);
}
