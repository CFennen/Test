package com.benchmark.service;

import com.benchmark.common.compute.CryptoWorkload;
import com.benchmark.common.compute.JsonWorkload;
import com.benchmark.common.compute.MathWorkload;
import com.benchmark.service.account.AccountService;
import com.benchmark.service.asset.AssetService;
import com.benchmark.service.auditlog.AuditLogService;
import com.benchmark.service.campaign.CampaignService;
import com.benchmark.service.contract.ContractService;
import com.benchmark.service.customer.CustomerService;
import com.benchmark.service.department.DepartmentService;
import com.benchmark.service.employee.EmployeeService;
import com.benchmark.service.invoice.InvoiceService;
import com.benchmark.service.license.LicenseService;
import com.benchmark.service.milestone.MilestoneService;
import com.benchmark.service.order.OrderService;
import com.benchmark.service.payment.PaymentService;
import com.benchmark.service.product.ProductService;
import com.benchmark.service.project.ProjectService;
import com.benchmark.service.shipment.ShipmentService;
import com.benchmark.service.subscription.SubscriptionService;
import com.benchmark.service.ticket.TicketService;
import com.benchmark.service.vendor.VendorService;
import com.benchmark.service.warehouse.WarehouseService;
import java.util.LinkedHashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class BenchmarkOrchestrationService {

    private final AccountService accountService;
    private final OrderService orderService;
    private final InvoiceService invoiceService;
    private final ProductService productService;
    private final CustomerService customerService;
    private final ShipmentService shipmentService;
    private final WarehouseService warehouseService;
    private final PaymentService paymentService;
    private final ContractService contractService;
    private final TicketService ticketService;
    private final EmployeeService employeeService;
    private final DepartmentService departmentService;
    private final ProjectService projectService;
    private final MilestoneService milestoneService;
    private final AssetService assetService;
    private final VendorService vendorService;
    private final CampaignService campaignService;
    private final SubscriptionService subscriptionService;
    private final LicenseService licenseService;
    private final AuditLogService auditLogService;

    @Transactional
    public Map<String, Integer> seedAllVerticals(String prefix, int itemsPerVertical) {
        Map<String, Integer> counts = new LinkedHashMap<>();
        counts.put("accounts", accountService.createDeterministicBatch(prefix, itemsPerVertical).size());
        counts.put("orders", orderService.createDeterministicBatch(prefix, itemsPerVertical).size());
        counts.put("invoices", invoiceService.createDeterministicBatch(prefix, itemsPerVertical).size());
        counts.put("products", productService.createDeterministicBatch(prefix, itemsPerVertical).size());
        counts.put("customers", customerService.createDeterministicBatch(prefix, itemsPerVertical).size());
        counts.put("shipments", shipmentService.createDeterministicBatch(prefix, itemsPerVertical).size());
        counts.put("warehouses", warehouseService.createDeterministicBatch(prefix, itemsPerVertical).size());
        counts.put("payments", paymentService.createDeterministicBatch(prefix, itemsPerVertical).size());
        counts.put("contracts", contractService.createDeterministicBatch(prefix, itemsPerVertical).size());
        counts.put("tickets", ticketService.createDeterministicBatch(prefix, itemsPerVertical).size());
        counts.put("employees", employeeService.createDeterministicBatch(prefix, itemsPerVertical).size());
        counts.put("departments", departmentService.createDeterministicBatch(prefix, itemsPerVertical).size());
        counts.put("projects", projectService.createDeterministicBatch(prefix, itemsPerVertical).size());
        counts.put("milestones", milestoneService.createDeterministicBatch(prefix, itemsPerVertical).size());
        counts.put("assets", assetService.createDeterministicBatch(prefix, itemsPerVertical).size());
        counts.put("vendors", vendorService.createDeterministicBatch(prefix, itemsPerVertical).size());
        counts.put("campaigns", campaignService.createDeterministicBatch(prefix, itemsPerVertical).size());
        counts.put("subscriptions", subscriptionService.createDeterministicBatch(prefix, itemsPerVertical).size());
        counts.put("licenses", licenseService.createDeterministicBatch(prefix, itemsPerVertical).size());
        counts.put("auditLogs", auditLogService.createDeterministicBatch(prefix, itemsPerVertical).size());
        return counts;
    }

    @Transactional(readOnly = true)
    public Map<String, Long> summarizeCounts() {
        Map<String, Long> summary = new LinkedHashMap<>();
        summary.put("accounts", accountService.count());
        summary.put("orders", orderService.count());
        summary.put("invoices", invoiceService.count());
        summary.put("products", productService.count());
        summary.put("customers", customerService.count());
        summary.put("shipments", shipmentService.count());
        summary.put("warehouses", warehouseService.count());
        summary.put("payments", paymentService.count());
        summary.put("contracts", contractService.count());
        summary.put("tickets", ticketService.count());
        summary.put("employees", employeeService.count());
        summary.put("departments", departmentService.count());
        summary.put("projects", projectService.count());
        summary.put("milestones", milestoneService.count());
        summary.put("assets", assetService.count());
        summary.put("vendors", vendorService.count());
        summary.put("campaigns", campaignService.count());
        summary.put("subscriptions", subscriptionService.count());
        summary.put("licenses", licenseService.count());
        summary.put("auditLogs", auditLogService.count());
        return summary;
    }

    public Map<String, Object> executeDeterministicCompute(String seed, int intensity) {
        int clamped = Math.max(1, Math.min(intensity, 10));
        String digest = CryptoWorkload.sha256Chain(seed, 25_000 * clamped);
        int primes = MathWorkload.countPrimesUpTo(250_000 * clamped);
        long jsonBytes = JsonWorkload.roundTripBatch(25 * clamped, 10);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("seed", seed);
        result.put("intensity", clamped);
        result.put("digest", digest);
        result.put("primes", primes);
        result.put("jsonBytes", jsonBytes);
        return result;
    }
}
