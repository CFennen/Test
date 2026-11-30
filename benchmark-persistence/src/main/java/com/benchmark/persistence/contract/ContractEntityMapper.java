package com.benchmark.persistence.contract;

import com.benchmark.domain.contract.ContractModel;
import java.util.List;
import org.mapstruct.Mapper;

@Mapper
public interface ContractEntityMapper {

    ContractEntity toEntity(ContractModel model);

    ContractModel toModel(ContractEntity entity);

    List<ContractModel> toModels(List<ContractEntity> entities);
}
