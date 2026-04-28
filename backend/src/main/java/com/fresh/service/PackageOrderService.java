package com.fresh.service;

import com.fresh.entity.PackagePlan;
import com.fresh.entity.PackageOrder;
import com.fresh.store.InMemoryStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class PackageOrderService {

    @Autowired
    private InMemoryStore store;

    @Autowired
    private PackageService packageService;

    public List<PackageOrder> getAllOrders() {
        List<PackageOrder> orders = store.getAllOrders();
        for (PackageOrder order : orders) {
            refreshOrderProgress(order);
        }
        return orders;
    }

    public Optional<PackageOrder> getOrderById(String id) {
        PackageOrder order = store.getOrders().get(id);
        if (order != null) {
            refreshOrderProgress(order);
        }
        return Optional.ofNullable(order);
    }

    private void refreshOrderProgress(PackageOrder order) {
        if (order.getDeliverySchedule() == null) return;
        
        long deliveredCount = order.getDeliverySchedule().stream()
                .filter(item -> item.getStatus() == PackageOrder.DeliveryScheduleItem.DeliveryStatus.DELIVERED)
                .count();
        
        long pausedCount = order.getDeliverySchedule().stream()
                .filter(item -> item.getStatus() == PackageOrder.DeliveryScheduleItem.DeliveryStatus.PAUSED || 
                        Boolean.TRUE.equals(item.getIsPaused()))
                .count();
        
        order.setDeliveredCount((int) deliveredCount);
        order.setPausedCount((int) pausedCount);
        order.setPendingCount(order.getTotalDeliveries() - (int) deliveredCount - (int) pausedCount);
    }

    public List<PackageOrder> getOrdersByUserId(String userId) {
        List<PackageOrder> orders = store.getAllOrders().stream()
                .filter(order -> userId.equals(order.getUserId()))
                .collect(Collectors.toList());
        for (PackageOrder order : orders) {
            refreshOrderProgress(order);
        }
        return orders;
    }

    public List<PackageOrder> getActiveOrders() {
        List<PackageOrder> orders = store.getAllOrders().stream()
                .filter(order -> order.getStatus() == PackageOrder.OrderStatus.ACTIVE)
                .collect(Collectors.toList());
        for (PackageOrder order : orders) {
            refreshOrderProgress(order);
        }
        return orders;
    }

    public PackageOrder createOrder(PackageOrder orderRequest) {
        Optional<PackagePlan> pkgOpt = packageService.getPackageById(orderRequest.getPackageId());
        if (!pkgOpt.isPresent()) {
            throw new RuntimeException("Package not found");
        }

        PackagePlan pkg = pkgOpt.get();
        PackageOrder order = new PackageOrder();
        
        String id = store.generateOrderId();
        order.setId(id);
        order.setUserId(orderRequest.getUserId());
        order.setPackageId(pkg.getId());
        order.setPackageName(pkg.getName());
        order.setPackageType(pkg.getType());
        order.setStartDate(orderRequest.getStartDate() != null ? orderRequest.getStartDate() : LocalDate.now());
        order.setTotalDeliveries(pkg.getDeliveryCount());
        order.setDeliveredCount(0);
        order.setPendingCount(pkg.getDeliveryCount());
        order.setPausedCount(0);
        order.setTotalPrice(pkg.getOriginalPrice());
        order.setPaidPrice(pkg.getDiscountPrice());
        order.setDiscountAmount(pkg.getOriginalPrice().subtract(pkg.getDiscountPrice()));
        order.setStatus(PackageOrder.OrderStatus.ACTIVE);
        order.setDeliverySchedule(generateDeliverySchedule(order.getStartDate(), pkg.getDeliveryCount()));
        order.setDeliveryAddress(orderRequest.getDeliveryAddress());
        order.setContactPerson(orderRequest.getContactPerson());
        order.setContactPhone(orderRequest.getContactPhone());
        order.setCreateTime(LocalDate.now());
        order.setUpdateTime(LocalDate.now());

        store.getOrders().put(id, order);
        return order;
    }

    private List<PackageOrder.DeliveryScheduleItem> generateDeliverySchedule(LocalDate startDate, int deliveryCount) {
        List<PackageOrder.DeliveryScheduleItem> schedule = new ArrayList<>();
        
        LocalDate currentDate = startDate;
        for (int i = 1; i <= deliveryCount; i++) {
            PackageOrder.DeliveryScheduleItem item = new PackageOrder.DeliveryScheduleItem();
            item.setSequenceNumber(i);
            item.setScheduledDate(currentDate);
            item.setStatus(PackageOrder.DeliveryScheduleItem.DeliveryStatus.SCHEDULED);
            item.setIsPaused(false);
            schedule.add(item);
            
            if (i < deliveryCount) {
                currentDate = currentDate.plusDays(3);
            }
        }
        
        return schedule;
    }

    public Optional<PackageOrder> pauseDelivery(String orderId, int sequenceNumber) {
        PackageOrder order = store.getOrders().get(orderId);
        if (order == null) {
            return Optional.empty();
        }

        for (PackageOrder.DeliveryScheduleItem item : order.getDeliverySchedule()) {
            if (item.getSequenceNumber() == sequenceNumber && 
                item.getStatus() == PackageOrder.DeliveryScheduleItem.DeliveryStatus.SCHEDULED) {
                item.setIsPaused(true);
                item.setStatus(PackageOrder.DeliveryScheduleItem.DeliveryStatus.PAUSED);
                order.setPausedCount(order.getPausedCount() + 1);
                order.setPendingCount(order.getPendingCount() - 1);
                order.setUpdateTime(LocalDate.now());
                
                shiftSubsequentDeliveries(order, sequenceNumber);
                return Optional.of(order);
            }
        }
        
        return Optional.empty();
    }

    private void shiftSubsequentDeliveries(PackageOrder order, int pausedSequence) {
        List<PackageOrder.DeliveryScheduleItem> schedule = order.getDeliverySchedule();
        for (PackageOrder.DeliveryScheduleItem item : schedule) {
            if (item.getSequenceNumber() > pausedSequence && 
                item.getStatus() == PackageOrder.DeliveryScheduleItem.DeliveryStatus.SCHEDULED) {
                item.setScheduledDate(item.getScheduledDate().plusDays(3));
            }
        }
    }

    public Optional<PackageOrder> resumeDelivery(String orderId, int sequenceNumber) {
        PackageOrder order = store.getOrders().get(orderId);
        if (order == null) {
            return Optional.empty();
        }

        for (PackageOrder.DeliveryScheduleItem item : order.getDeliverySchedule()) {
            if (item.getSequenceNumber() == sequenceNumber && 
                item.getStatus() == PackageOrder.DeliveryScheduleItem.DeliveryStatus.PAUSED) {
                item.setIsPaused(false);
                item.setStatus(PackageOrder.DeliveryScheduleItem.DeliveryStatus.SCHEDULED);
                order.setPausedCount(order.getPausedCount() - 1);
                order.setPendingCount(order.getPendingCount() + 1);
                order.setUpdateTime(LocalDate.now());
                return Optional.of(order);
            }
        }
        
        return Optional.empty();
    }

    public Optional<PackageOrder> cancelOrder(String orderId) {
        PackageOrder order = store.getOrders().get(orderId);
        if (order == null) {
            return Optional.empty();
        }
        
        order.setStatus(PackageOrder.OrderStatus.CANCELLED);
        order.setUpdateTime(LocalDate.now());
        
        for (PackageOrder.DeliveryScheduleItem item : order.getDeliverySchedule()) {
            if (item.getStatus() == PackageOrder.DeliveryScheduleItem.DeliveryStatus.SCHEDULED ||
                item.getStatus() == PackageOrder.DeliveryScheduleItem.DeliveryStatus.PAUSED) {
                item.setStatus(PackageOrder.DeliveryScheduleItem.DeliveryStatus.CANCELLED);
            }
        }
        
        return Optional.of(order);
    }

    public List<PackageOrder.DeliveryScheduleItem> getDeliveriesForDate(LocalDate date) {
        List<PackageOrder.DeliveryScheduleItem> deliveries = new ArrayList<>();
        
        for (PackageOrder order : getActiveOrders()) {
            for (PackageOrder.DeliveryScheduleItem item : order.getDeliverySchedule()) {
                if (item.getScheduledDate().equals(date) && 
                    item.getStatus() == PackageOrder.DeliveryScheduleItem.DeliveryStatus.SCHEDULED) {
                    deliveries.add(item);
                }
            }
        }
        
        return deliveries;
    }
}
