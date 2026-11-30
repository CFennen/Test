package com.benchmark.domain.project;

import java.util.List;
import org.mapstruct.Mapper;

@Mapper
public interface ProjectDomainMapper {

    ProjectModel toModel(ProjectCreateRequest request);

    ProjectSummaryDto toSummary(ProjectModel model);

    ProjectDetailDto toDetail(ProjectModel model);

    List<ProjectSummaryDto> toSummaryList(List<ProjectModel> models);
}
