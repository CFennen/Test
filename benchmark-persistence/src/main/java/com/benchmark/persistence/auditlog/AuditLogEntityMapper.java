package com.benchmark.persistence.auditlog;

import com.benchmark.domain.auditlog.AuditLogModel;
import java.util.List;
import org.mapstruct.Mapper;

@Mapper
public interface AuditLogEntityMapper {

    AuditLogEntity toEntity(AuditLogModel model);

    AuditLogModel toModel(AuditLogEntity entity);

    List<AuditLogModel> toModels(List<AuditLogEntity> entities);
}
