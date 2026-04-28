package com.fresh.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class RefundRecord {
    private String id;
    private String orderId;
    private String deliveryOrderId;
    private String userId;
    private RefundType refundType;
    private RefundReason refundReason;
    private BigDecimal refundAmount;
    private RefundStatus status;
    private String description;
    private LocalDate createTime;
    private LocalDate processTime;

    public enum RefundType {
        SUBSTITUTION_DIFFERENCE,
        WEIGHING_DIFFERENCE,
        DELIVERY_FAILURE,
        ORDER_CANCELLATION,
        QUALITY_ISSUE
    }

    public enum RefundReason {
        OUT_OF_STOCK_SUBSTITUTION,
        WEIGHT_DIFFERENCE,
        DELIVERY_FAILED,
        CUSTOMER_CANCELLED,
        PRODUCT_QUALITY,
        DAMAGED_DURING_DELIVERY
    }

    public enum RefundStatus {
        PENDING,
        APPROVED,
        PROCESSED,
        REJECTED
    }
}
