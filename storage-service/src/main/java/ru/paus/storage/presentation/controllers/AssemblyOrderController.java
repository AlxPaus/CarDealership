package ru.paus.storage.presentation.controllers;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ru.paus.storage.order.AssemblyOrder;
import ru.paus.storage.presentation.dto.AssemblyOrderDTO;
import ru.paus.storage.services.AssemblyOrderService;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/warehouse/assembly-orders")
@PreAuthorize("hasAnyRole('WAREHOUSE_ADMIN', 'ADMIN')")
public class AssemblyOrderController {

    private final AssemblyOrderService assemblyOrderService;

    public AssemblyOrderController(AssemblyOrderService assemblyOrderService) {
        this.assemblyOrderService = assemblyOrderService;
    }

    @PostMapping
    public AssemblyOrderDTO.Response create(@RequestBody AssemblyOrderDTO.CreateRequest request) {
        AssemblyOrder order = assemblyOrderService.createAssemblyOrder(request.sourceOrderId());
        return mapToResponse(order);
    }

    @GetMapping
    public List<AssemblyOrderDTO.Response> getAll() {
        return assemblyOrderService.getAllAssemblyOrders().stream()
                .map(this::mapToResponse)
                .toList();
    }

    @GetMapping("/{id}")
    public AssemblyOrderDTO.Response getById(@PathVariable UUID id) {
        AssemblyOrder order = assemblyOrderService.getAssemblyOrder(id);
        return mapToResponse(order);
    }

    @PatchMapping("/{id}/status")
    public AssemblyOrderDTO.Response updateStatus(@PathVariable UUID id, @RequestBody AssemblyOrderDTO.UpdateStatusRequest request) {
        AssemblyOrder order = assemblyOrderService.updateStatus(id, request.status());
        return mapToResponse(order);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable UUID id) {
        assemblyOrderService.deleteAssemblyOrder(id);
    }

    private AssemblyOrderDTO.Response mapToResponse(AssemblyOrder order) {
        return new AssemblyOrderDTO.Response(order.getId(), order.getSourceOrderId(), order.getStatus());
    }
}