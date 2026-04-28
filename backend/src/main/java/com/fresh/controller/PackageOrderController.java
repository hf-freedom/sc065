package com.fresh.controller;

import com.fresh.entity.PackageOrder;
import com.fresh.service.PackageOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "*")
public class PackageOrderController {

    @Autowired
    private PackageOrderService packageOrderService;

    @GetMapping
    public List<PackageOrder> getAllOrders() {
        return packageOrderService.getAllOrders();
    }

    @GetMapping("/active")
    public List<PackageOrder> getActiveOrders() {
        return packageOrderService.getActiveOrders();
    }

    @GetMapping("/{id}")
    public ResponseEntity<PackageOrder> getOrderById(@PathVariable String id) {
        return packageOrderService.getOrderById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/user/{userId}")
    public List<PackageOrder> getOrdersByUserId(@PathVariable String userId) {
        return packageOrderService.getOrdersByUserId(userId);
    }

    @PostMapping
    public PackageOrder createOrder(@RequestBody PackageOrder order) {
        return packageOrderService.createOrder(order);
    }

    @PostMapping("/{orderId}/pause/{sequenceNumber}")
    public ResponseEntity<PackageOrder> pauseDelivery(
            @PathVariable String orderId,
            @PathVariable Integer sequenceNumber) {
        return packageOrderService.pauseDelivery(orderId, sequenceNumber)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/{orderId}/resume/{sequenceNumber}")
    public ResponseEntity<PackageOrder> resumeDelivery(
            @PathVariable String orderId,
            @PathVariable Integer sequenceNumber) {
        return packageOrderService.resumeDelivery(orderId, sequenceNumber)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/{orderId}/cancel")
    public ResponseEntity<PackageOrder> cancelOrder(@PathVariable String orderId) {
        return packageOrderService.cancelOrder(orderId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
