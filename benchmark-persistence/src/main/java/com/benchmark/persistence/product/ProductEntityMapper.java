package com.benchmark.persistence.product;

import com.benchmark.domain.product.ProductModel;
import java.util.List;
import org.mapstruct.Mapper;

@Mapper
public interface ProductEntityMapper {

    ProductEntity toEntity(ProductModel model);

    ProductModel toModel(ProductEntity entity);

    List<ProductModel> toModels(List<ProductEntity> entities);
}
