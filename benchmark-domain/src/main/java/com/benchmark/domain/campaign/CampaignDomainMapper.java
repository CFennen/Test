package com.benchmark.domain.campaign;

import java.util.List;
import org.mapstruct.Mapper;

@Mapper
public interface CampaignDomainMapper {

    CampaignModel toModel(CampaignCreateRequest request);

    CampaignSummaryDto toSummary(CampaignModel model);

    CampaignDetailDto toDetail(CampaignModel model);

    List<CampaignSummaryDto> toSummaryList(List<CampaignModel> models);
}
