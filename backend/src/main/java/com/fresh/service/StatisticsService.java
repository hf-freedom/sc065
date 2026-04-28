package com.fresh.service;

import com.fresh.entity.DailyStatistics;
import com.fresh.entity.DeliveryOrder;
import com.fresh.entity.ProductInventory;
import com.fresh.entity.RefundRecord;
import com.fresh.store.InMemoryStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class StatisticsService {

    @Autowired
    private InMemoryStore store;

    @Autowired
    private InventoryService inventoryService;

    public List<DailyStatistics> getAllStatistics() {
        return store.getAllStatistics();
    }

    public Optional<DailyStatistics> getStatisticsByDate(LocalDate date) {
        return store.getAllStatistics().stream()
                .filter(s -> date.equals(s.getStatisticsDate()))
                .findFirst();
    }

    public DailyStatistics generateDailyStatistics(LocalDate date) {
        DailyStatistics stats = new DailyStatistics();
        stats.setId(store.generateStatsId());
        stats.setStatisticsDate(date);
        stats.setCreateTime(LocalDate.now());

        int totalCreated = 0;
        int totalCompleted = 0;
        int totalFailed = 0;
        int totalSubstitutions = 0;
        int totalRefunds = 0;
        BigDecimal totalRefundAmount = BigDecimal.ZERO;
        BigDecimal totalWasteAmount = BigDecimal.ZERO;
        int totalWasteItems = 0;

        for (DeliveryOrder delivery : store.getAllDeliveryOrders()) {
            if (delivery.getScheduledDate() != null && delivery.getScheduledDate().equals(date)) {
                totalCreated++;
            }

            if (delivery.getActualDeliveryDate() != null && delivery.getActualDeliveryDate().equals(date)) {
                if (delivery.getStatus() == DeliveryOrder.DeliveryStatus.DELIVERED) {
                    totalCompleted++;
                } else if (delivery.getStatus() == DeliveryOrder.DeliveryStatus.FAILED) {
                    totalFailed++;
                }
            }

            if (delivery.getSubstitutions() != null) {
                totalSubstitutions += delivery.getSubstitutions().size();
            }
        }

        stats.setTotalDeliveriesCreated(totalCreated);
        stats.setTotalDeliveriesCompleted(totalCompleted);
        stats.setTotalDeliveriesFailed(totalFailed);

        if (totalCompleted + totalFailed > 0) {
            BigDecimal successRate = new BigDecimal(totalCompleted)
                    .divide(new BigDecimal(totalCompleted + totalFailed), 4, RoundingMode.HALF_UP)
                    .multiply(new BigDecimal("100"));
            stats.setDeliverySuccessRate(successRate);
        } else {
            stats.setDeliverySuccessRate(BigDecimal.ZERO);
        }

        stats.setTotalSubstitutions(totalSubstitutions);

        for (RefundRecord refund : store.getAllRefunds()) {
            if (refund.getCreateTime() != null && refund.getCreateTime().equals(date)) {
                totalRefunds++;
                if (refund.getRefundAmount() != null) {
                    totalRefundAmount = totalRefundAmount.add(refund.getRefundAmount());
                }
            }
        }

        stats.setTotalRefunds(totalRefunds);
        stats.setTotalRefundAmount(totalRefundAmount);

        List<ProductInventory> expiredInventories = inventoryService.getExpiredInventories(date);
        for (ProductInventory inv : expiredInventories) {
            totalWasteItems++;
            Optional<com.fresh.entity.Product> productOpt = store.getProducts().values().stream()
                    .filter(p -> p.getId().equals(inv.getProductId()))
                    .findFirst();
            
            if (productOpt.isPresent()) {
                BigDecimal wasteValue = productOpt.get().getPrice().multiply(inv.getQuantity());
                totalWasteAmount = totalWasteAmount.add(wasteValue);
            }
            
            inventoryService.markAsExpired(inv.getId());
        }

        stats.setTotalWasteItems(totalWasteItems);
        stats.setTotalWasteAmount(totalWasteAmount);

        store.getStatistics().put(stats.getId(), stats);
        return stats;
    }
}
