package com.benchmark.domain.milestone;

import java.util.List;
import org.mapstruct.Mapper;

@Mapper
public interface MilestoneDomainMapper {

    MilestoneModel toModel(MilestoneCreateRequest request);

    MilestoneSummaryDto toSummary(MilestoneModel model);

    MilestoneDetailDto toDetail(MilestoneModel model);

    List<MilestoneSummaryDto> toSummaryList(List<MilestoneModel> models);
}
