package com.benchmark.domain.account;

import java.util.List;
import org.mapstruct.Mapper;

@Mapper
public interface AccountDomainMapper {

    AccountModel toModel(AccountCreateRequest request);

    AccountSummaryDto toSummary(AccountModel model);

    AccountDetailDto toDetail(AccountModel model);

    List<AccountSummaryDto> toSummaryList(List<AccountModel> models);
}
