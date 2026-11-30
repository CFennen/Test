package com.benchmark.persistence.milestone;

import com.benchmark.domain.milestone.MilestoneModel;
import java.util.List;
import org.mapstruct.Mapper;

@Mapper
public interface MilestoneEntityMapper {

    MilestoneEntity toEntity(MilestoneModel model);

    MilestoneModel toModel(MilestoneEntity entity);

    List<MilestoneModel> toModels(List<MilestoneEntity> entities);
}
