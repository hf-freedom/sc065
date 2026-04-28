package com.fresh.service;

import com.fresh.entity.*;
import com.fresh.store.InMemoryStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class DeliveryOrderService {

    @Autowired
    private InMemoryStore store;

    @Autowired
    private InventoryService inventoryService;

    @Autowired
    private ProductService productService;

    @Autowired
    private PackageService packageService;

    @Autowired
    private PackageOrderService packageOrderService;

    @Autowired
    private RefundService refundService;

    public List<DeliveryOrder> getAllDeliveryOrders() {
        return store.getAllDeliveryOrders();
    }

    public Optional<DeliveryOrder> getDeliveryOrderById(String id) {
        return Optional.ofNullable(store.getDeliveryOrders().get(id));
    }

    public List<DeliveryOrder> getDeliveryOrdersByOrderId(String orderId) {
        return store.getAllDeliveryOrders().stream()
                .filter(del -> orderId.equals(del.getOrderId()))
                .collect(java.util.stream.Collectors.toList());
    }

    public List<DeliveryOrder> getDeliveryOrdersForDate(LocalDate date) {
        return store.getAllDeliveryOrders().stream()
                .filter(del -> date.equals(del.getScheduledDate()))
                .collect(java.util.stream.Collectors.toList());
    }

    public DeliveryOrder createDeliveryOrder(PackageOrder order, PackageOrder.DeliveryScheduleItem scheduleItem) {
        Optional<PackagePlan> pkgOpt = packageService.getPackageById(order.getPackageId());
        if (!pkgOpt.isPresent()) {
            throw new RuntimeException("Package not found");
        }

        PackagePlan pkg = pkgOpt.get();
        PackagePlan.DeliveryDayPlan dayPlan = pkg.getDeliveryDayPlans().stream()
                .filter(dp -> dp.getDayNumber().equals((scheduleItem.getSequenceNumber() - 1) % pkg.getDeliveryDayPlans().size() + 1))
                .findFirst()
                .orElse(pkg.getDeliveryDayPlans().get(0));

        DeliveryOrder deliveryOrder = new DeliveryOrder();
        String id = store.generateDeliveryId();
        deliveryOrder.setId(id);
        deliveryOrder.setOrderId(order.getId());
        deliveryOrder.setUserId(order.getUserId());
        deliveryOrder.setSequenceNumber(scheduleItem.getSequenceNumber());
        deliveryOrder.setScheduledDate(scheduleItem.getScheduledDate());
        deliveryOrder.setStatus(DeliveryOrder.DeliveryStatus.CREATED);
        deliveryOrder.setDeliveryAddress(order.getDeliveryAddress());
        deliveryOrder.setContactPerson(order.getContactPerson());
        deliveryOrder.setContactPhone(order.getContactPhone());
        deliveryOrder.setCreateTime(LocalDate.now());
        deliveryOrder.setUpdateTime(LocalDate.now());

        List<DeliveryOrder.DeliveryItem> items = new ArrayList<>();
        List<SubstitutionRecord> substitutions = new ArrayList<>();
        BigDecimal estimatedTotal = BigDecimal.ZERO;

        for (PackagePlan.PackageItem pkgItem : dayPlan.getItems()) {
            Optional<Product> productOpt = productService.getProductById(pkgItem.getProductId());
            if (!productOpt.isPresent()) continue;

            Product product = productOpt.get();
            BigDecimal requiredQuantity = pkgItem.getEstimatedWeight() != null ? 
                    pkgItem.getEstimatedWeight() : pkgItem.getEstimatedQuantity();

            DeliveryOrder.DeliveryItem item = new DeliveryOrder.DeliveryItem();
            item.setProductId(product.getId());
            item.setProductName(product.getName());
            item.setEstimatedQuantity(pkgItem.getEstimatedQuantity());
            item.setEstimatedWeight(pkgItem.getEstimatedWeight());
            item.setEstimatedPrice(pkgItem.getEstimatedPrice());
            item.setIsReplaced(false);

            if (!inventoryService.checkInventoryAvailable(product.getId(), requiredQuantity, scheduleItem.getScheduledDate())) {
                Optional<SubstitutionResult> substitutionOpt = findSubstitution(product, requiredQuantity, scheduleItem.getScheduledDate());
                
                if (substitutionOpt.isPresent()) {
                    SubstitutionResult result = substitutionOpt.get();
                    item.setProductId(result.replacementProduct.getId());
                    item.setProductName(result.replacementProduct.getName());
                    item.setOriginalProductId(product.getId());
                    item.setIsReplaced(true);

                    BigDecimal replacementPrice = result.replacementProduct.getPrice()
                            .multiply(requiredQuantity).setScale(2, RoundingMode.HALF_UP);
                    item.setEstimatedPrice(replacementPrice);

                    SubstitutionRecord substitution = new SubstitutionRecord();
                    substitution.setId(store.generateSubstitutionId());
                    substitution.setDeliveryOrderId(id);
                    substitution.setOriginalProductId(product.getId());
                    substitution.setOriginalProductName(product.getName());
                    substitution.setReplacementProductId(result.replacementProduct.getId());
                    substitution.setReplacementProductName(result.replacementProduct.getName());
                    substitution.setReason(SubstitutionRecord.SubstitutionReason.OUT_OF_STOCK);
                    substitution.setOriginalPrice(pkgItem.getEstimatedPrice());
                    substitution.setReplacementPrice(replacementPrice);
                    substitution.setPriceDifference(replacementPrice.subtract(pkgItem.getEstimatedPrice()));
                    substitution.setStatus(SubstitutionRecord.SubstitutionStatus.PENDING);
                    substitution.setCreateTime(LocalDate.now());
                    
                    substitutions.add(substitution);
                    store.getSubstitutions().put(substitution.getId(), substitution);

                    inventoryService.reserveInventory(result.replacementProduct.getId(), requiredQuantity, scheduleItem.getScheduledDate());
                }
            } else {
                inventoryService.reserveInventory(product.getId(), requiredQuantity, scheduleItem.getScheduledDate());
            }

            items.add(item);
            estimatedTotal = estimatedTotal.add(item.getEstimatedPrice());
        }

        deliveryOrder.setItems(items);
        deliveryOrder.setSubstitutions(substitutions);
        deliveryOrder.setEstimatedTotal(estimatedTotal);
        deliveryOrder.setActualTotal(estimatedTotal);
        deliveryOrder.setPriceDifference(BigDecimal.ZERO);
        deliveryOrder.setPriceAdjustmentType(DeliveryOrder.PriceAdjustmentType.NONE);

        store.getDeliveryOrders().put(id, deliveryOrder);

        scheduleItem.setDeliveryOrderId(id);

        return deliveryOrder;
    }

    private Optional<SubstitutionResult> findSubstitution(Product originalProduct, BigDecimal requiredQuantity, LocalDate deliveryDate) {
        List<Product> alternatives = productService.getAlternativeProducts(originalProduct.getId());
        
        for (Product alternative : alternatives) {
            if (inventoryService.checkInventoryAvailable(alternative.getId(), requiredQuantity, deliveryDate)) {
                return Optional.of(new SubstitutionResult(alternative));
            }
        }
        
        return Optional.empty();
    }

    private static class SubstitutionResult {
        Product replacementProduct;
        
        SubstitutionResult(Product product) {
            this.replacementProduct = product;
        }
    }

    public void confirmWeighing(String deliveryOrderId, List<WeighingItem> weighingItems) {
        DeliveryOrder deliveryOrder = store.getDeliveryOrders().get(deliveryOrderId);
        if (deliveryOrder == null) {
            throw new RuntimeException("Delivery order not found");
        }

        BigDecimal actualTotal = BigDecimal.ZERO;
        BigDecimal estimatedTotal = deliveryOrder.getEstimatedTotal();

        for (WeighingItem weighingItem : weighingItems) {
            for (DeliveryOrder.DeliveryItem item : deliveryOrder.getItems()) {
                if (item.getProductId().equals(weighingItem.productId)) {
                    Optional<Product> productOpt = productService.getProductById(item.getProductId());
                    if (!productOpt.isPresent()) continue;

                    Product product = productOpt.get();
                    item.setActualWeight(weighingItem.actualWeight);
                    item.setActualQuantity(weighingItem.actualQuantity != null ? 
                            weighingItem.actualQuantity : weighingItem.actualWeight);

                    BigDecimal actualPrice;
                    if (product.getWeighingType() == Product.WeighingType.WEIGHED) {
                        actualPrice = product.getPrice().multiply(weighingItem.actualWeight)
                                .setScale(2, RoundingMode.HALF_UP);
                    } else {
                        actualPrice = product.getPrice().multiply(item.getActualQuantity())
                                .setScale(2, RoundingMode.HALF_UP);
                    }
                    
                    item.setActualPrice(actualPrice);
                    actualTotal = actualTotal.add(actualPrice);
                }
            }
        }

        deliveryOrder.setActualTotal(actualTotal);
        deliveryOrder.setPriceDifference(actualTotal.subtract(estimatedTotal));

        if (actualTotal.compareTo(estimatedTotal) < 0) {
            deliveryOrder.setPriceAdjustmentType(DeliveryOrder.PriceAdjustmentType.REFUND);
            refundService.createWeighingRefund(deliveryOrder, estimatedTotal.subtract(actualTotal));
        } else if (actualTotal.compareTo(estimatedTotal) > 0) {
            deliveryOrder.setPriceAdjustmentType(DeliveryOrder.PriceAdjustmentType.SUPPLEMENT);
        } else {
            deliveryOrder.setPriceAdjustmentType(DeliveryOrder.PriceAdjustmentType.NONE);
        }

        deliveryOrder.setStatus(DeliveryOrder.DeliveryStatus.CONFIRMED);
        deliveryOrder.setUpdateTime(LocalDate.now());
    }

    public Optional<DeliveryOrder> markAsDelivered(String deliveryOrderId) {
        DeliveryOrder deliveryOrder = store.getDeliveryOrders().get(deliveryOrderId);
        if (deliveryOrder == null) {
            return Optional.empty();
        }
        
        deliveryOrder.setStatus(DeliveryOrder.DeliveryStatus.DELIVERED);
        deliveryOrder.setActualDeliveryDate(LocalDate.now());
        deliveryOrder.setUpdateTime(LocalDate.now());

        PackageOrder order = store.getOrders().get(deliveryOrder.getOrderId());
        if (order != null) {
            for (PackageOrder.DeliveryScheduleItem item : order.getDeliverySchedule()) {
                if (item.getSequenceNumber().equals(deliveryOrder.getSequenceNumber())) {
                    item.setStatus(PackageOrder.DeliveryScheduleItem.DeliveryStatus.DELIVERED);
                    break;
                }
            }
        }

        updateOrderDeliveryCount(deliveryOrder.getOrderId());

        return Optional.of(deliveryOrder);
    }

    public Optional<DeliveryOrder> markAsFailed(String deliveryOrderId, 
            DeliveryOrder.DeliveryFailureReason reason, String description) {
        DeliveryOrder deliveryOrder = store.getDeliveryOrders().get(deliveryOrderId);
        if (deliveryOrder == null) {
            return Optional.empty();
        }
        
        deliveryOrder.setStatus(DeliveryOrder.DeliveryStatus.FAILED);
        deliveryOrder.setFailureReason(reason);
        deliveryOrder.setFailureDescription(description);
        deliveryOrder.setUpdateTime(LocalDate.now());

        handleDeliveryFailure(deliveryOrder, reason);

        return Optional.of(deliveryOrder);
    }

    private void handleDeliveryFailure(DeliveryOrder deliveryOrder, DeliveryOrder.DeliveryFailureReason reason) {
        switch (reason) {
            case CUSTOMER_ABSENT:
            case WRONG_ADDRESS:
                rescheduleDelivery(deliveryOrder);
                break;
            case PRODUCT_DAMAGED:
            case DELIVERY_DELAYED:
                refundService.createDeliveryFailureRefund(deliveryOrder);
                break;
            case OTHER:
                break;
        }
    }

    private void rescheduleDelivery(DeliveryOrder deliveryOrder) {
        PackageOrder order = store.getOrders().get(deliveryOrder.getOrderId());
        if (order == null) return;

        for (PackageOrder.DeliveryScheduleItem item : order.getDeliverySchedule()) {
            if (item.getDeliveryOrderId() != null && item.getDeliveryOrderId().equals(deliveryOrder.getId())) {
                item.setScheduledDate(item.getScheduledDate().plusDays(1));
                item.setStatus(PackageOrder.DeliveryScheduleItem.DeliveryStatus.SCHEDULED);
                item.setDeliveryOrderId(null);
                break;
            }
        }
    }

    private void updateOrderDeliveryCount(String orderId) {
        PackageOrder order = store.getOrders().get(orderId);
        if (order == null) return;

        long deliveredCount = order.getDeliverySchedule().stream()
                .filter(item -> item.getStatus() == PackageOrder.DeliveryScheduleItem.DeliveryStatus.DELIVERED)
                .count();
        
        order.setDeliveredCount((int) deliveredCount);
        order.setPendingCount(order.getTotalDeliveries() - (int) deliveredCount - order.getPausedCount());
        
        if (order.getDeliveredCount().equals(order.getTotalDeliveries())) {
            order.setStatus(PackageOrder.OrderStatus.COMPLETED);
        }
        
        order.setUpdateTime(LocalDate.now());
    }

    public DeliveryOrder createDeliveryOrderByOrderIdAndSequence(String orderId, Integer sequenceNumber) {
        Optional<PackageOrder> orderOpt = packageOrderService.getOrderById(orderId);
        if (!orderOpt.isPresent()) {
            throw new RuntimeException("Order not found: " + orderId);
        }
        
        PackageOrder order = orderOpt.get();
        
        for (PackageOrder.DeliveryScheduleItem scheduleItem : order.getDeliverySchedule()) {
            if (scheduleItem.getSequenceNumber().equals(sequenceNumber)) {
                if (scheduleItem.getDeliveryOrderId() != null) {
                    throw new RuntimeException("Delivery already created for this sequence: " + sequenceNumber);
                }
                if (Boolean.TRUE.equals(scheduleItem.getIsPaused()) || 
                    scheduleItem.getStatus() == PackageOrder.DeliveryScheduleItem.DeliveryStatus.PAUSED) {
                    throw new RuntimeException("Delivery is paused, please resume first");
                }
                return createDeliveryOrder(order, scheduleItem);
            }
        }
        
        throw new RuntimeException("Sequence number not found: " + sequenceNumber);
    }

    public static class WeighingItem {
        public String productId;
        public BigDecimal actualWeight;
        public BigDecimal actualQuantity;
    }
}
