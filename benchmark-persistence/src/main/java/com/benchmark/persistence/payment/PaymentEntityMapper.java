package com.benchmark.persistence.payment;

import com.benchmark.domain.payment.PaymentModel;
import java.util.List;
import org.mapstruct.Mapper;

@Mapper
public interface PaymentEntityMapper {

    PaymentEntity toEntity(PaymentModel model);

    PaymentModel toModel(PaymentEntity entity);

    List<PaymentModel> toModels(List<PaymentEntity> entities);
}
