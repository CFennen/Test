package com.benchmark.persistence.shipment;

import com.benchmark.domain.shipment.ShipmentModel;
import java.util.List;
import org.mapstruct.Mapper;

@Mapper
public interface ShipmentEntityMapper {

    ShipmentEntity toEntity(ShipmentModel model);

    ShipmentModel toModel(ShipmentEntity entity);

    List<ShipmentModel> toModels(List<ShipmentEntity> entities);
}
