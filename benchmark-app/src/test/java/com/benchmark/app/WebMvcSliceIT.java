package com.benchmark.app;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.benchmark.app.web.AccountController;
import com.benchmark.common.dto.RecordStatus;
import com.benchmark.domain.account.AccountDetailDto;
import com.benchmark.domain.account.AccountSummaryDto;
import com.benchmark.service.account.AccountService;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(AccountController.class)
class WebMvcSliceIT {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AccountService accountService;

    @Test
    void webMvcSliceSerializationAndValidation() throws Exception {
        when(accountService.create(any())).thenReturn(AccountDetailDto.builder()
                .id(42L)
                .code("SLICE-001")
                .title("Slice Account")
                .category("core")
                .status(RecordStatus.ACTIVE)
                .priority(50)
                .amount(BigDecimal.valueOf(25000, 2))
                .checksum("abc123")
                .build());

        when(accountService.findAll()).thenReturn(List.of(AccountSummaryDto.builder()
                .id(42L)
                .code("SLICE-001")
                .title("Slice Account")
                .category("core")
                .status(RecordStatus.ACTIVE)
                .priority(50)
                .amount(BigDecimal.valueOf(25000, 2))
                .build()));

        mockMvc.perform(post("/api/v1/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "code": "SLICE-001",
                                  "title": "Slice Account",
                                  "category": "core",
                                  "status": "ACTIVE",
                                  "priority": 50,
                                  "amount": 250.00
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(42));

        mockMvc.perform(get("/api/v1/accounts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].code").value("SLICE-001"));
    }
}
