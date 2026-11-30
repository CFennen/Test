package com.benchmark.domain.auditlog;

import java.util.List;
import org.mapstruct.Mapper;

@Mapper
public interface AuditLogDomainMapper {

    AuditLogModel toModel(AuditLogCreateRequest request);

    AuditLogSummaryDto toSummary(AuditLogModel model);

    AuditLogDetailDto toDetail(AuditLogModel model);

    List<AuditLogSummaryDto> toSummaryList(List<AuditLogModel> models);
}
