package com.benchmark.persistence.warehouse;

import com.benchmark.domain.warehouse.WarehouseModel;
import java.util.List;
import org.mapstruct.Mapper;

@Mapper
public interface WarehouseEntityMapper {

    WarehouseEntity toEntity(WarehouseModel model);

    WarehouseModel toModel(WarehouseEntity entity);

    List<WarehouseModel> toModels(List<WarehouseEntity> entities);
}
