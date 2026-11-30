package com.benchmark.domain.product;

import java.util.List;
import org.mapstruct.Mapper;

@Mapper
public interface ProductDomainMapper {

    ProductModel toModel(ProductCreateRequest request);

    ProductSummaryDto toSummary(ProductModel model);

    ProductDetailDto toDetail(ProductModel model);

    List<ProductSummaryDto> toSummaryList(List<ProductModel> models);
}
