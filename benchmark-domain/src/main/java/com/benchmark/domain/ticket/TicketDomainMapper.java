package com.benchmark.domain.ticket;

import java.util.List;
import org.mapstruct.Mapper;

@Mapper
public interface TicketDomainMapper {

    TicketModel toModel(TicketCreateRequest request);

    TicketSummaryDto toSummary(TicketModel model);

    TicketDetailDto toDetail(TicketModel model);

    List<TicketSummaryDto> toSummaryList(List<TicketModel> models);
}
