package com.benchmark.domain.asset;

import java.util.List;
import org.mapstruct.Mapper;

@Mapper
public interface AssetDomainMapper {

    AssetModel toModel(AssetCreateRequest request);

    AssetSummaryDto toSummary(AssetModel model);

    AssetDetailDto toDetail(AssetModel model);

    List<AssetSummaryDto> toSummaryList(List<AssetModel> models);
}
