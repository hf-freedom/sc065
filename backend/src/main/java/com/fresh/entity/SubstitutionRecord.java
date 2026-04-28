package com.fresh.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class SubstitutionRecord {
    private String id;
    private String deliveryOrderId;
    private String originalProductId;
    private String originalProductName;
    private String replacementProductId;
    private String replacementProductName;
    private SubstitutionReason reason;
    private BigDecimal originalPrice;
    private BigDecimal replacementPrice;
    private BigDecimal priceDifference;
    private SubstitutionStatus status;
    private LocalDate createTime;

    public enum SubstitutionReason {
        OUT_OF_STOCK,
        EXPIRED,
        QUALITY_ISSUE
    }

    public enum SubstitutionStatus {
        PENDING,
        ACCEPTED,
        REJECTED
    }
}
