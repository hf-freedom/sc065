package com.fresh.scheduler;

import com.fresh.entity.PackageOrder;
import com.fresh.entity.PackageOrder.DeliveryScheduleItem;
import com.fresh.service.DeliveryOrderService;
import com.fresh.service.PackageOrderService;
import com.fresh.service.StatisticsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
public class DeliveryScheduler {

    private static final Logger logger = LoggerFactory.getLogger(DeliveryScheduler.class);

    @Autowired
    private PackageOrderService packageOrderService;

    @Autowired
    private DeliveryOrderService deliveryOrderService;

    @Autowired
    private StatisticsService statisticsService;

    @Scheduled(cron = "0 0 8 * * ?")
    public void generateDeliveryOrders() {
        LocalDate today = LocalDate.now();
        logger.info("开始生成 {} 的配送单", today);

        List<PackageOrder> activeOrders = packageOrderService.getActiveOrders();
        int generatedCount = 0;

        for (PackageOrder order : activeOrders) {
            for (DeliveryScheduleItem scheduleItem : order.getDeliverySchedule()) {
                if (scheduleItem.getScheduledDate().equals(today) &&
                    scheduleItem.getStatus() == DeliveryScheduleItem.DeliveryStatus.SCHEDULED &&
                    scheduleItem.getDeliveryOrderId() == null) {
                    
                    try {
                        deliveryOrderService.createDeliveryOrder(order, scheduleItem);
                        generatedCount++;
                        logger.info("已为订单 {} 生成配送单，配送序号: {}", order.getId(), scheduleItem.getSequenceNumber());
                    } catch (Exception e) {
                        logger.error("生成配送单失败，订单ID: {}, 错误: {}", order.getId(), e.getMessage());
                    }
                }
            }
        }

        logger.info("{} 配送单生成完成，共生成 {} 个", today, generatedCount);
    }

    @Scheduled(cron = "0 0 22 * * ?")
    public void generateDailyStatistics() {
        LocalDate today = LocalDate.now();
        logger.info("开始生成 {} 的每日统计", today);

        try {
            statisticsService.generateDailyStatistics(today);
            logger.info("{} 每日统计生成完成", today);
        } catch (Exception e) {
            logger.error("生成每日统计失败，错误: {}", e.getMessage());
        }
    }

    public void manualGenerateDeliveryOrders(LocalDate date) {
        logger.info("手动触发生成 {} 的配送单", date);

        List<PackageOrder> activeOrders = packageOrderService.getActiveOrders();
        int generatedCount = 0;

        for (PackageOrder order : activeOrders) {
            for (DeliveryScheduleItem scheduleItem : order.getDeliverySchedule()) {
                if (scheduleItem.getScheduledDate().equals(date) &&
                    scheduleItem.getStatus() == DeliveryScheduleItem.DeliveryStatus.SCHEDULED &&
                    scheduleItem.getDeliveryOrderId() == null) {
                    
                    try {
                        deliveryOrderService.createDeliveryOrder(order, scheduleItem);
                        generatedCount++;
                        logger.info("已为订单 {} 生成配送单，配送序号: {}", order.getId(), scheduleItem.getSequenceNumber());
                    } catch (Exception e) {
                        logger.error("生成配送单失败，订单ID: {}, 错误: {}", order.getId(), e.getMessage());
                    }
                }
            }
        }

        logger.info("{} 配送单生成完成，共生成 {} 个", date, generatedCount);
    }

    public void manualGenerateStatistics(LocalDate date) {
        logger.info("手动触发生成 {} 的每日统计", date);
        try {
            statisticsService.generateDailyStatistics(date);
            logger.info("{} 每日统计生成完成", date);
        } catch (Exception e) {
            logger.error("生成每日统计失败，错误: {}", e.getMessage());
        }
    }
}
