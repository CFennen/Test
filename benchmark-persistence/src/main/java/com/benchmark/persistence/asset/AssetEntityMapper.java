package com.benchmark.persistence.asset;

import com.benchmark.domain.asset.AssetModel;
import java.util.List;
import org.mapstruct.Mapper;

@Mapper
public interface AssetEntityMapper {

    AssetEntity toEntity(AssetModel model);

    AssetModel toModel(AssetEntity entity);

    List<AssetModel> toModels(List<AssetEntity> entities);
}
