package com.fresh.controller;

import com.fresh.entity.DeliveryOrder;
import com.fresh.service.DeliveryOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/deliveries")
@CrossOrigin(origins = "*")
public class DeliveryOrderController {

    @Autowired
    private DeliveryOrderService deliveryOrderService;

    @GetMapping
    public List<DeliveryOrder> getAllDeliveryOrders() {
        return deliveryOrderService.getAllDeliveryOrders();
    }

    @GetMapping("/{id}")
    public ResponseEntity<DeliveryOrder> getDeliveryOrderById(@PathVariable String id) {
        return deliveryOrderService.getDeliveryOrderById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/order/{orderId}")
    public List<DeliveryOrder> getDeliveryOrdersByOrderId(@PathVariable String orderId) {
        return deliveryOrderService.getDeliveryOrdersByOrderId(orderId);
    }

    @GetMapping("/date/{date}")
    public List<DeliveryOrder> getDeliveryOrdersForDate(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return deliveryOrderService.getDeliveryOrdersForDate(date);
    }

    @PostMapping("/{id}/weigh")
    public ResponseEntity<Void> confirmWeighing(
            @PathVariable String id,
            @RequestBody List<DeliveryOrderService.WeighingItem> weighingItems) {
        try {
            deliveryOrderService.confirmWeighing(id, weighingItems);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/{id}/deliver")
    public ResponseEntity<DeliveryOrder> markAsDelivered(@PathVariable String id) {
        return deliveryOrderService.markAsDelivered(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/{id}/fail")
    public ResponseEntity<DeliveryOrder> markAsFailed(
            @PathVariable String id,
            @RequestParam DeliveryOrder.DeliveryFailureReason reason,
            @RequestParam(required = false) String description) {
        return deliveryOrderService.markAsFailed(id, reason, description != null ? description : "")
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/generate")
    public ResponseEntity<DeliveryOrder> generateDeliveryOrder(
            @RequestParam String orderId,
            @RequestParam Integer sequenceNumber) {
        try {
            DeliveryOrder deliveryOrder = deliveryOrderService.createDeliveryOrderByOrderIdAndSequence(orderId, sequenceNumber);
            return ResponseEntity.ok(deliveryOrder);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
}
