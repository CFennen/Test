package com.benchmark.persistence.ticket;

import com.benchmark.domain.ticket.TicketModel;
import java.util.List;
import org.mapstruct.Mapper;

@Mapper
public interface TicketEntityMapper {

    TicketEntity toEntity(TicketModel model);

    TicketModel toModel(TicketEntity entity);

    List<TicketModel> toModels(List<TicketEntity> entities);
}
