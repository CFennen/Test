package com.benchmark.domain.subscription;

import java.util.List;
import org.mapstruct.Mapper;

@Mapper
public interface SubscriptionDomainMapper {

    SubscriptionModel toModel(SubscriptionCreateRequest request);

    SubscriptionSummaryDto toSummary(SubscriptionModel model);

    SubscriptionDetailDto toDetail(SubscriptionModel model);

    List<SubscriptionSummaryDto> toSummaryList(List<SubscriptionModel> models);
}
