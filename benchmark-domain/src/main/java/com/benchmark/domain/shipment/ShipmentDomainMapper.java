package com.benchmark.domain.shipment;

import java.util.List;
import org.mapstruct.Mapper;

@Mapper
public interface ShipmentDomainMapper {

    ShipmentModel toModel(ShipmentCreateRequest request);

    ShipmentSummaryDto toSummary(ShipmentModel model);

    ShipmentDetailDto toDetail(ShipmentModel model);

    List<ShipmentSummaryDto> toSummaryList(List<ShipmentModel> models);
}
