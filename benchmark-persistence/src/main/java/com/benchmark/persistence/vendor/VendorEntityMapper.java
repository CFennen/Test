package com.benchmark.persistence.vendor;

import com.benchmark.domain.vendor.VendorModel;
import java.util.List;
import org.mapstruct.Mapper;

@Mapper
public interface VendorEntityMapper {

    VendorEntity toEntity(VendorModel model);

    VendorModel toModel(VendorEntity entity);

    List<VendorModel> toModels(List<VendorEntity> entities);
}
