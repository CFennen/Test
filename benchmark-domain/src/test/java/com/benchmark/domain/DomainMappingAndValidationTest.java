package com.benchmark.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.benchmark.common.BenchmarkConfig;
import com.benchmark.common.dto.RecordStatus;
import com.benchmark.domain.account.AccountCreateRequest;
import com.benchmark.domain.account.AccountDomainMapper;
import com.benchmark.domain.account.AccountModel;
import com.benchmark.domain.customer.CustomerCreateRequest;
import com.benchmark.domain.customer.CustomerDomainMapper;
import com.benchmark.domain.customer.CustomerModel;
import com.benchmark.domain.invoice.InvoiceCreateRequest;
import com.benchmark.domain.invoice.InvoiceDomainMapper;
import com.benchmark.domain.invoice.InvoiceModel;
import com.benchmark.domain.order.OrderCreateRequest;
import com.benchmark.domain.order.OrderDomainMapper;
import com.benchmark.domain.order.OrderModel;
import com.benchmark.domain.product.ProductCreateRequest;
import com.benchmark.domain.product.ProductDomainMapper;
import com.benchmark.domain.product.ProductModel;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mapstruct.factory.Mappers;

class DomainMappingAndValidationTest {

    private static ValidatorFactory validatorFactory;
    private static Validator validator;

    private static final AccountDomainMapper ACCOUNT_MAPPER = Mappers.getMapper(AccountDomainMapper.class);
    private static final OrderDomainMapper ORDER_MAPPER = Mappers.getMapper(OrderDomainMapper.class);
    private static final InvoiceDomainMapper INVOICE_MAPPER = Mappers.getMapper(InvoiceDomainMapper.class);
    private static final ProductDomainMapper PRODUCT_MAPPER = Mappers.getMapper(ProductDomainMapper.class);
    private static final CustomerDomainMapper CUSTOMER_MAPPER = Mappers.getMapper(CustomerDomainMapper.class);

    @BeforeAll
    static void initValidator() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @AfterAll
    static void closeValidator() {
        if (validatorFactory != null) {
            validatorFactory.close();
        }
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 2, 3, 4})
    void mapStructThroughputAcrossVerticals(int batch) {
        int count = 25_000 * BenchmarkConfig.scale();
        RecordStatus[] statuses = RecordStatus.values();
        List<AccountModel> accounts = new ArrayList<>(count);
        List<OrderModel> orders = new ArrayList<>(count);

        for (int i = 0; i < count; i++) {
            String suffix = batch + "-" + i;
            RecordStatus status = statuses[i % statuses.length];
            BigDecimal amount = BigDecimal.valueOf((i % 500) * 10L + 100L, 2);

            AccountModel acc = ACCOUNT_MAPPER.toModel(AccountCreateRequest.builder()
                    .code("ACC-" + suffix).title("Account " + suffix).description("Desc " + suffix)
                    .category("tier-" + (i % 4)).status(status).priority((i % 100) + 1).amount(amount)
                    .build());
            OrderModel ord = ORDER_MAPPER.toModel(OrderCreateRequest.builder()
                    .code("ORD-" + suffix).title("Order " + suffix).description("Desc " + suffix)
                    .category("tier-" + (i % 4)).status(status).priority((i % 100) + 1).amount(amount)
                    .build());
            InvoiceModel inv = INVOICE_MAPPER.toModel(InvoiceCreateRequest.builder()
                    .code("INV-" + suffix).title("Invoice " + suffix).description("Desc " + suffix)
                    .category("tier-" + (i % 4)).status(status).priority((i % 100) + 1).amount(amount)
                    .build());
            ProductModel prod = PRODUCT_MAPPER.toModel(ProductCreateRequest.builder()
                    .code("PRD-" + suffix).title("Product " + suffix).description("Desc " + suffix)
                    .category("tier-" + (i % 4)).status(status).priority((i % 100) + 1).amount(amount)
                    .build());
            CustomerModel cust = CUSTOMER_MAPPER.toModel(CustomerCreateRequest.builder()
                    .code("CUS-" + suffix).title("Customer " + suffix).description("Desc " + suffix)
                    .category("tier-" + (i % 4)).status(status).priority((i % 100) + 1).amount(amount)
                    .build());

            assertThat(INVOICE_MAPPER.toDetail(inv).getCode()).isEqualTo("INV-" + suffix);
            assertThat(PRODUCT_MAPPER.toSummary(prod).getCode()).isEqualTo("PRD-" + suffix);
            assertThat(CUSTOMER_MAPPER.toDetail(cust).getCode()).isEqualTo("CUS-" + suffix);

            accounts.add(acc);
            orders.add(ord);
        }

        assertThat(ACCOUNT_MAPPER.toSummaryList(accounts)).hasSize(count);
        assertThat(ORDER_MAPPER.toSummaryList(orders)).hasSize(count);
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 2, 3, 4})
    void beanValidationThroughput(int batch) {
        int count = 12_000 * BenchmarkConfig.scale();
        int validCount = 0;

        for (int i = 0; i < count; i++) {
            AccountCreateRequest req = AccountCreateRequest.builder()
                    .code("VAL-" + batch + "-" + i)
                    .title("Validated Account " + i)
                    .description("Deterministic bean validation workload")
                    .category("cat-" + (i % 5))
                    .status(RecordStatus.ACTIVE)
                    .priority((i % 100) + 1)
                    .amount(BigDecimal.valueOf(1999, 2))
                    .build();
            if (validator.validate(req).isEmpty()) {
                validCount++;
            }
        }
        assertThat(validCount).isEqualTo(count);
    }
}
