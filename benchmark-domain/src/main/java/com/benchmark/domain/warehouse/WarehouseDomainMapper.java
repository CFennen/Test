package com.benchmark.domain.warehouse;

import java.util.List;
import org.mapstruct.Mapper;

@Mapper
public interface WarehouseDomainMapper {

    WarehouseModel toModel(WarehouseCreateRequest request);

    WarehouseSummaryDto toSummary(WarehouseModel model);

    WarehouseDetailDto toDetail(WarehouseModel model);

    List<WarehouseSummaryDto> toSummaryList(List<WarehouseModel> models);
}
