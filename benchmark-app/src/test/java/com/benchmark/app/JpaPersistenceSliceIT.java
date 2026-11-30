package com.benchmark.app;

import static org.assertj.core.api.Assertions.assertThat;

import com.benchmark.common.BenchmarkConfig;
import com.benchmark.common.dto.RecordStatus;
import com.benchmark.persistence.account.AccountEntity;
import com.benchmark.persistence.account.AccountRepository;
import com.benchmark.persistence.customer.CustomerEntity;
import com.benchmark.persistence.customer.CustomerRepository;
import com.benchmark.persistence.order.OrderEntity;
import com.benchmark.persistence.order.OrderRepository;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

@DataJpaTest
class JpaPersistenceSliceIT {

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Test
    void hibernateBatchInsertAndIndexedQueries() {
        int rows = 400 * BenchmarkConfig.scale();
        List<AccountEntity> accounts = new ArrayList<>(rows);
        List<OrderEntity> orders = new ArrayList<>(rows);
        List<CustomerEntity> customers = new ArrayList<>(rows);

        for (int i = 0; i < rows; i++) {
            RecordStatus status = RecordStatus.values()[i % RecordStatus.values().length];
            AccountEntity acc = new AccountEntity();
            acc.setCode("JPA-ACC-" + i);
            acc.setTitle("JPA Account " + i);
            acc.setCategory("cat-" + (i % 8));
            acc.setStatus(status);
            acc.setPriority((i % 100) + 1);
            acc.setAmount(BigDecimal.valueOf((i + 1L) * 10L, 2));
            accounts.add(acc);

            OrderEntity ord = new OrderEntity();
            ord.setCode("JPA-ORD-" + i);
            ord.setTitle("JPA Order " + i);
            ord.setCategory("cat-" + (i % 8));
            ord.setStatus(status);
            ord.setPriority((i % 100) + 1);
            ord.setAmount(BigDecimal.valueOf((i + 1L) * 20L, 2));
            orders.add(ord);

            CustomerEntity cust = new CustomerEntity();
            cust.setCode("JPA-CUS-" + i);
            cust.setTitle("JPA Customer " + i);
            cust.setCategory("cat-" + (i % 8));
            cust.setStatus(status);
            cust.setPriority((i % 100) + 1);
            cust.setAmount(BigDecimal.valueOf((i + 1L) * 30L, 2));
            customers.add(cust);
        }

        accountRepository.saveAllAndFlush(accounts);
        orderRepository.saveAllAndFlush(orders);
        customerRepository.saveAllAndFlush(customers);

        assertThat(accountRepository.countByStatus(RecordStatus.ACTIVE)).isEqualTo(rows / 4L);
        assertThat(orderRepository.findByStatusOrderByPriorityDesc(RecordStatus.ACTIVE)).hasSize(rows / 4);
        assertThat(customerRepository.findByCategory("cat-0")).hasSize(rows / 8);
    }
}
