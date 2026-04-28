package com.fresh.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
public class DeliveryOrder {
    private String id;
    private String orderId;
    private String userId;
    private Integer sequenceNumber;
    private LocalDate scheduledDate;
    private LocalDate actualDeliveryDate;
    private DeliveryStatus status;
    private List<DeliveryItem> items;
    private List<SubstitutionRecord> substitutions;
    private BigDecimal estimatedTotal;
    private BigDecimal actualTotal;
    private BigDecimal priceDifference;
    private PriceAdjustmentType priceAdjustmentType;
    private String deliveryAddress;
    private String contactPerson;
    private String contactPhone;
    private DeliveryFailureReason failureReason;
    private String failureDescription;
    private LocalDate createTime;
    private LocalDate updateTime;

    public enum DeliveryStatus {
        CREATED,
        CONFIRMED,
        IN_TRANSIT,
        DELIVERED,
        FAILED,
        CANCELLED,
        RETURNED
    }

    public enum PriceAdjustmentType {
        NONE,
        REFUND,
        SUPPLEMENT
    }

    public enum DeliveryFailureReason {
        CUSTOMER_ABSENT,
        WRONG_ADDRESS,
        PRODUCT_DAMAGED,
        DELIVERY_DELAYED,
        OTHER
    }

    @Data
    public static class DeliveryItem {
        private String productId;
        private String productName;
        private BigDecimal estimatedQuantity;
        private BigDecimal estimatedWeight;
        private BigDecimal estimatedPrice;
        private BigDecimal actualQuantity;
        private BigDecimal actualWeight;
        private BigDecimal actualPrice;
        private Boolean isReplaced;
        private String originalProductId;
        private String batchNo;
    }
}
