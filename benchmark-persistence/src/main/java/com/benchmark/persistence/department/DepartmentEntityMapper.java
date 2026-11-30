package com.benchmark.persistence.department;

import com.benchmark.domain.department.DepartmentModel;
import java.util.List;
import org.mapstruct.Mapper;

@Mapper
public interface DepartmentEntityMapper {

    DepartmentEntity toEntity(DepartmentModel model);

    DepartmentModel toModel(DepartmentEntity entity);

    List<DepartmentModel> toModels(List<DepartmentEntity> entities);
}
