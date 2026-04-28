package com.fresh.controller;

import com.fresh.entity.RefundRecord;
import com.fresh.service.RefundService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/refunds")
@CrossOrigin(origins = "*")
public class RefundController {

    @Autowired
    private RefundService refundService;

    @GetMapping
    public List<RefundRecord> getAllRefunds() {
        return refundService.getAllRefunds();
    }

    @GetMapping("/{id}")
    public ResponseEntity<RefundRecord> getRefundById(@PathVariable String id) {
        return refundService.getRefundById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/order/{orderId}")
    public List<RefundRecord> getRefundsByOrderId(@PathVariable String orderId) {
        return refundService.getRefundsByOrderId(orderId);
    }

    @PostMapping("/{orderId}/cancellation")
    public RefundRecord createCancellationRefund(@PathVariable String orderId) {
        return refundService.createCancellationRefund(orderId);
    }

    @PostMapping("/{id}/approve")
    public ResponseEntity<RefundRecord> approveRefund(@PathVariable String id) {
        return refundService.approveRefund(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/{id}/process")
    public ResponseEntity<RefundRecord> processRefund(@PathVariable String id) {
        return refundService.processRefund(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/{id}/reject")
    public ResponseEntity<RefundRecord> rejectRefund(
            @PathVariable String id,
            @RequestParam String reason) {
        return refundService.rejectRefund(id, reason)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
