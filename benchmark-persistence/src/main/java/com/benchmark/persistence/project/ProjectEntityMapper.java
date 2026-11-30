package com.benchmark.persistence.project;

import com.benchmark.domain.project.ProjectModel;
import java.util.List;
import org.mapstruct.Mapper;

@Mapper
public interface ProjectEntityMapper {

    ProjectEntity toEntity(ProjectModel model);

    ProjectModel toModel(ProjectEntity entity);

    List<ProjectModel> toModels(List<ProjectEntity> entities);
}
