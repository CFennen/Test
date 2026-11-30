package com.benchmark.persistence.account;

import com.benchmark.domain.account.AccountModel;
import java.util.List;
import org.mapstruct.Mapper;

@Mapper
public interface AccountEntityMapper {

    AccountEntity toEntity(AccountModel model);

    AccountModel toModel(AccountEntity entity);

    List<AccountModel> toModels(List<AccountEntity> entities);
}
