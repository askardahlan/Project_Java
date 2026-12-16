package com.inventori.fnb.controller;
import com.inventori.fnb.dto.StockOpnameDecisionRequest;
import com.inventori.fnb.dto.StockOpnameRequest;
import com.inventori.fnb.dto.StockOpnameResponse;
import com.inventori.fnb.service.StockOpnameService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
@RestController
@RequestMapping("/api/stock-opnames")
@PreAuthorize("hasAnyRole('SUPER_ADMIN','OPERATIONAL_MANAGER','HEAD_WAREHOUSE')")
@Tag(name = "Stock Opname", description = "Pengajuan dan keputusan stock opname")
public class StockOpnameController {
    private final StockOpnameService service;
    public StockOpnameController(StockOpnameService service) { this.service = service; }
    @PostMapping @ResponseStatus(HttpStatus.CREATED) @Operation(summary = "Ajukan stock opname")
    public StockOpnameResponse submit(@Valid @RequestBody StockOpnameRequest r) { return StockOpnameResponse.from(service.submit(r.itemId(), r.physicalQty(), r.reason(), r.reference(), r.submittedBy())); }
    @PostMapping("/{id}/approve") @ResponseStatus(HttpStatus.NO_CONTENT) @PreAuthorize("hasAnyRole('SUPER_ADMIN','OPERATIONAL_MANAGER')") @Operation(summary = "Setujui stock opname")
    public void approve(@PathVariable Long id, @Valid @RequestBody StockOpnameDecisionRequest r) { service.approve(id, r.decidedBy()); }
    @PostMapping("/{id}/reject") @ResponseStatus(HttpStatus.NO_CONTENT) @PreAuthorize("hasAnyRole('SUPER_ADMIN','OPERATIONAL_MANAGER')") @Operation(summary = "Tolak stock opname")
    public void reject(@PathVariable Long id, @Valid @RequestBody StockOpnameDecisionRequest r) { service.reject(id, r.decidedBy()); }
}
