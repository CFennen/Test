package com.benchmark.persistence.subscription;

import com.benchmark.domain.subscription.SubscriptionModel;
import java.util.List;
import org.mapstruct.Mapper;

@Mapper
public interface SubscriptionEntityMapper {

    SubscriptionEntity toEntity(SubscriptionModel model);

    SubscriptionModel toModel(SubscriptionEntity entity);

    List<SubscriptionModel> toModels(List<SubscriptionEntity> entities);
}
