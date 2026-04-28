package com.fresh.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
public class PackageOrder {
    private String id;
    private String userId;
    private String packageId;
    private String packageName;
    private PackagePlan.PackageType packageType;
    private LocalDate startDate;
    private Integer totalDeliveries;
    private Integer deliveredCount;
    private Integer pendingCount;
    private Integer pausedCount;
    private BigDecimal totalPrice;
    private BigDecimal paidPrice;
    private BigDecimal discountAmount;
    private String deliveryAddress;
    private String contactPerson;
    private String contactPhone;
    private OrderStatus status;
    private List<DeliveryScheduleItem> deliverySchedule;
    private LocalDate createTime;
    private LocalDate updateTime;

    public enum OrderStatus {
        PENDING_PAYMENT,
        ACTIVE,
        PAUSED,
        CANCELLED,
        COMPLETED
    }

    @Data
    public static class DeliveryScheduleItem {
        private Integer sequenceNumber;
        private LocalDate scheduledDate;
        private DeliveryStatus status;
        private String deliveryOrderId;
        private Boolean isPaused;

        public enum DeliveryStatus {
            SCHEDULED,
            PAUSED,
            DELIVERED,
            CANCELLED
        }
    }
}
