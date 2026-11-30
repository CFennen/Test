package com.benchmark.domain.license;

import java.util.List;
import org.mapstruct.Mapper;

@Mapper
public interface LicenseDomainMapper {

    LicenseModel toModel(LicenseCreateRequest request);

    LicenseSummaryDto toSummary(LicenseModel model);

    LicenseDetailDto toDetail(LicenseModel model);

    List<LicenseSummaryDto> toSummaryList(List<LicenseModel> models);
}
