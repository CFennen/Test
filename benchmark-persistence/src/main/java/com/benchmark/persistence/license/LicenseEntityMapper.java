package com.benchmark.persistence.license;

import com.benchmark.domain.license.LicenseModel;
import java.util.List;
import org.mapstruct.Mapper;

@Mapper
public interface LicenseEntityMapper {

    LicenseEntity toEntity(LicenseModel model);

    LicenseModel toModel(LicenseEntity entity);

    List<LicenseModel> toModels(List<LicenseEntity> entities);
}
