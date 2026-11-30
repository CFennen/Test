package com.benchmark.persistence.campaign;

import com.benchmark.domain.campaign.CampaignModel;
import java.util.List;
import org.mapstruct.Mapper;

@Mapper
public interface CampaignEntityMapper {

    CampaignEntity toEntity(CampaignModel model);

    CampaignModel toModel(CampaignEntity entity);

    List<CampaignModel> toModels(List<CampaignEntity> entities);
}
