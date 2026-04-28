package com.fresh.controller;

import com.fresh.scheduler.DeliveryScheduler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/scheduler")
@CrossOrigin(origins = "*")
public class SchedulerController {

    @Autowired
    private DeliveryScheduler deliveryScheduler;

    @PostMapping("/deliveries/{date}")
    public void generateDeliveryOrders(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        deliveryScheduler.manualGenerateDeliveryOrders(date);
    }

    @PostMapping("/deliveries/today")
    public void generateTodayDeliveryOrders() {
        deliveryScheduler.manualGenerateDeliveryOrders(LocalDate.now());
    }

    @PostMapping("/statistics/{date}")
    public void generateStatistics(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        deliveryScheduler.manualGenerateStatistics(date);
    }

    @PostMapping("/statistics/today")
    public void generateTodayStatistics() {
        deliveryScheduler.manualGenerateStatistics(LocalDate.now());
    }
}
