package com.fresh.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class DailyStatistics {
    private String id;
    private LocalDate statisticsDate;
    private Integer totalDeliveriesCreated;
    private Integer totalDeliveriesCompleted;
    private Integer totalDeliveriesFailed;
    private BigDecimal deliverySuccessRate;
    private Integer totalSubstitutions;
    private Integer totalRefunds;
    private BigDecimal totalRefundAmount;
    private BigDecimal totalWasteAmount;
    private Integer totalWasteItems;
    private LocalDate createTime;
}
