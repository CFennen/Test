package com.benchmark.domain.invoice;

import java.util.List;
import org.mapstruct.Mapper;

@Mapper
public interface InvoiceDomainMapper {

    InvoiceModel toModel(InvoiceCreateRequest request);

    InvoiceSummaryDto toSummary(InvoiceModel model);

    InvoiceDetailDto toDetail(InvoiceModel model);

    List<InvoiceSummaryDto> toSummaryList(List<InvoiceModel> models);
}
