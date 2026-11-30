package com.benchmark.domain.vendor;

import java.util.List;
import org.mapstruct.Mapper;

@Mapper
public interface VendorDomainMapper {

    VendorModel toModel(VendorCreateRequest request);

    VendorSummaryDto toSummary(VendorModel model);

    VendorDetailDto toDetail(VendorModel model);

    List<VendorSummaryDto> toSummaryList(List<VendorModel> models);
}
