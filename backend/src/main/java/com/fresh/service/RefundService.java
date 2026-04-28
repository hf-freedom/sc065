package com.fresh.service;

import com.fresh.entity.DeliveryOrder;
import com.fresh.entity.PackagePlan;
import com.fresh.entity.PackageOrder;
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
public class RefundService {

    @Autowired
    private InMemoryStore store;

    @Autowired
    private PackageService packageService;

    public List<RefundRecord> getAllRefunds() {
        return store.getAllRefunds();
    }

    public Optional<RefundRecord> getRefundById(String id) {
        return Optional.ofNullable(store.getRefunds().get(id));
    }

    public List<RefundRecord> getRefundsByOrderId(String orderId) {
        return store.getAllRefunds().stream()
                .filter(refund -> orderId.equals(refund.getOrderId()))
                .collect(java.util.stream.Collectors.toList());
    }

    public RefundRecord createWeighingRefund(DeliveryOrder deliveryOrder, BigDecimal amount) {
        RefundRecord refund = new RefundRecord();
        refund.setId(store.generateRefundId());
        refund.setOrderId(deliveryOrder.getOrderId());
        refund.setDeliveryOrderId(deliveryOrder.getId());
        refund.setUserId(deliveryOrder.getUserId());
        refund.setRefundType(RefundRecord.RefundType.WEIGHING_DIFFERENCE);
        refund.setRefundReason(RefundRecord.RefundReason.WEIGHT_DIFFERENCE);
        refund.setRefundAmount(amount);
        refund.setStatus(RefundRecord.RefundStatus.PENDING);
        refund.setDescription("称重差价退款: 实际重量小于预估重量");
        refund.setCreateTime(LocalDate.now());
        store.getRefunds().put(refund.getId(), refund);
        return refund;
    }

    public RefundRecord createDeliveryFailureRefund(DeliveryOrder deliveryOrder) {
        RefundRecord refund = new RefundRecord();
        refund.setId(store.generateRefundId());
        refund.setOrderId(deliveryOrder.getOrderId());
        refund.setDeliveryOrderId(deliveryOrder.getId());
        refund.setUserId(deliveryOrder.getUserId());
        refund.setRefundType(RefundRecord.RefundType.DELIVERY_FAILURE);
        refund.setRefundReason(RefundRecord.RefundReason.DELIVERY_FAILED);
        refund.setRefundAmount(deliveryOrder.getActualTotal());
        refund.setStatus(RefundRecord.RefundStatus.PENDING);
        refund.setDescription("配送失败退款: " + deliveryOrder.getFailureDescription());
        refund.setCreateTime(LocalDate.now());
        store.getRefunds().put(refund.getId(), refund);
        return refund;
    }

    public RefundRecord createSubstitutionRefund(DeliveryOrder deliveryOrder, BigDecimal amount) {
        RefundRecord refund = new RefundRecord();
        refund.setId(store.generateRefundId());
        refund.setOrderId(deliveryOrder.getOrderId());
        refund.setDeliveryOrderId(deliveryOrder.getId());
        refund.setUserId(deliveryOrder.getUserId());
        refund.setRefundType(RefundRecord.RefundType.SUBSTITUTION_DIFFERENCE);
        refund.setRefundReason(RefundRecord.RefundReason.OUT_OF_STOCK_SUBSTITUTION);
        refund.setRefundAmount(amount);
        refund.setStatus(RefundRecord.RefundStatus.PENDING);
        refund.setDescription("缺货替换差价退款: 替换商品价格低于原商品");
        refund.setCreateTime(LocalDate.now());
        store.getRefunds().put(refund.getId(), refund);
        return refund;
    }

    public RefundRecord createCancellationRefund(String orderId) {
        PackageOrder order = store.getOrders().get(orderId);
        if (order == null) {
            throw new RuntimeException("Order not found");
        }

        Optional<PackagePlan> pkgOpt = packageService.getPackageById(order.getPackageId());
        if (!pkgOpt.isPresent()) {
            throw new RuntimeException("Package not found");
        }

        PackagePlan pkg = pkgOpt.get();
        BigDecimal refundAmount = calculateCancellationRefund(order, pkg);

        RefundRecord refund = new RefundRecord();
        refund.setId(store.generateRefundId());
        refund.setOrderId(orderId);
        refund.setUserId(order.getUserId());
        refund.setRefundType(RefundRecord.RefundType.ORDER_CANCELLATION);
        refund.setRefundReason(RefundRecord.RefundReason.CUSTOMER_CANCELLED);
        refund.setRefundAmount(refundAmount);
        refund.setStatus(RefundRecord.RefundStatus.PENDING);
        refund.setDescription(String.format(
                "套餐退订退款: 总配送%d次, 已配送%d次, 优惠比例%.2f%%",
                order.getTotalDeliveries(),
                order.getDeliveredCount(),
                pkg.getDiscountPrice().divide(pkg.getOriginalPrice(), 4, RoundingMode.HALF_UP).multiply(new BigDecimal("100"))
        ));
        refund.setCreateTime(LocalDate.now());
        store.getRefunds().put(refund.getId(), refund);
        return refund;
    }

    private BigDecimal calculateCancellationRefund(PackageOrder order, PackagePlan pkg) {
        int totalDeliveries = order.getTotalDeliveries();
        int deliveredCount = order.getDeliveredCount();
        int remainingCount = totalDeliveries - deliveredCount;

        if (remainingCount <= 0) {
            return BigDecimal.ZERO;
        }

        BigDecimal pricePerDelivery = pkg.getDiscountPrice()
                .divide(new BigDecimal(totalDeliveries), 2, RoundingMode.HALF_UP);
        
        BigDecimal baseRefund = pricePerDelivery.multiply(new BigDecimal(remainingCount));

        BigDecimal totalExistingRefunds = getRefundsByOrderId(order.getId()).stream()
                .filter(r -> r.getStatus() == RefundRecord.RefundStatus.PROCESSED ||
                        r.getStatus() == RefundRecord.RefundStatus.APPROVED)
                .map(RefundRecord::getRefundAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return baseRefund.subtract(totalExistingRefunds).max(BigDecimal.ZERO);
    }

    public Optional<RefundRecord> approveRefund(String refundId) {
        RefundRecord refund = store.getRefunds().get(refundId);
        if (refund == null) {
            return Optional.empty();
        }
        
        refund.setStatus(RefundRecord.RefundStatus.APPROVED);
        return Optional.of(refund);
    }

    public Optional<RefundRecord> processRefund(String refundId) {
        RefundRecord refund = store.getRefunds().get(refundId);
        if (refund == null) {
            return Optional.empty();
        }
        
        refund.setStatus(RefundRecord.RefundStatus.PROCESSED);
        refund.setProcessTime(LocalDate.now());
        return Optional.of(refund);
    }

    public Optional<RefundRecord> rejectRefund(String refundId, String reason) {
        RefundRecord refund = store.getRefunds().get(refundId);
        if (refund == null) {
            return Optional.empty();
        }
        
        refund.setStatus(RefundRecord.RefundStatus.REJECTED);
        refund.setDescription(refund.getDescription() + " (拒绝原因: " + reason + ")");
        return Optional.of(refund);
    }
}
