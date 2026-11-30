package com.benchmark.persistence.order;

import com.benchmark.domain.order.OrderModel;
import java.util.List;
import org.mapstruct.Mapper;

@Mapper
public interface OrderEntityMapper {

    OrderEntity toEntity(OrderModel model);

    OrderModel toModel(OrderEntity entity);

    List<OrderModel> toModels(List<OrderEntity> entities);
}
