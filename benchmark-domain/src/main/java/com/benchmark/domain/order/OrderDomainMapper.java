package com.benchmark.domain.order;

import java.util.List;
import org.mapstruct.Mapper;

@Mapper
public interface OrderDomainMapper {

    OrderModel toModel(OrderCreateRequest request);

    OrderSummaryDto toSummary(OrderModel model);

    OrderDetailDto toDetail(OrderModel model);

    List<OrderSummaryDto> toSummaryList(List<OrderModel> models);
}
