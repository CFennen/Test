package com.benchmark.persistence.customer;

import com.benchmark.domain.customer.CustomerModel;
import java.util.List;
import org.mapstruct.Mapper;

@Mapper
public interface CustomerEntityMapper {

    CustomerEntity toEntity(CustomerModel model);

    CustomerModel toModel(CustomerEntity entity);

    List<CustomerModel> toModels(List<CustomerEntity> entities);
}
