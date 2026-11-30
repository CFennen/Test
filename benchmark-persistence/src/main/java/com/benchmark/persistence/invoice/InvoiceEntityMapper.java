package com.benchmark.persistence.invoice;

import com.benchmark.domain.invoice.InvoiceModel;
import java.util.List;
import org.mapstruct.Mapper;

@Mapper
public interface InvoiceEntityMapper {

    InvoiceEntity toEntity(InvoiceModel model);

    InvoiceModel toModel(InvoiceEntity entity);

    List<InvoiceModel> toModels(List<InvoiceEntity> entities);
}
