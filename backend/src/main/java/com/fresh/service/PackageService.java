package com.fresh.service;

import com.fresh.entity.PackagePlan;
import com.fresh.store.InMemoryStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class PackageService {

    @Autowired
    private InMemoryStore store;

    public List<PackagePlan> getAllPackages() {
        return store.getAllPackagePlans();
    }

    public Optional<PackagePlan> getPackageById(String id) {
        return Optional.ofNullable(store.getPackagePlans().get(id));
    }

    public List<PackagePlan> getActivePackages() {
        return store.getAllPackagePlans().stream()
                .filter(p -> p.getStatus() == PackagePlan.PackageStatus.ACTIVE)
                .collect(java.util.stream.Collectors.toList());
    }

    public PackagePlan createPackage(PackagePlan pkg) {
        String id = store.generatePackageId();
        pkg.setId(id);
        pkg.setStatus(PackagePlan.PackageStatus.ACTIVE);
        pkg.setCreateTime(LocalDate.now());
        pkg.setUpdateTime(LocalDate.now());
        store.getPackagePlans().put(id, pkg);
        return pkg;
    }

    public Optional<PackagePlan> updatePackage(String id, PackagePlan pkgDetails) {
        PackagePlan pkg = store.getPackagePlans().get(id);
        if (pkg == null) {
            return Optional.empty();
        }
        
        pkg.setName(pkgDetails.getName());
        pkg.setType(pkgDetails.getType());
        pkg.setDeliveryCount(pkgDetails.getDeliveryCount());
        pkg.setOriginalPrice(pkgDetails.getOriginalPrice());
        pkg.setDiscountPrice(pkgDetails.getDiscountPrice());
        pkg.setDescription(pkgDetails.getDescription());
        pkg.setDeliveryDayPlans(pkgDetails.getDeliveryDayPlans());
        pkg.setStatus(pkgDetails.getStatus());
        pkg.setUpdateTime(LocalDate.now());
        
        return Optional.of(pkg);
    }

    public boolean deletePackage(String id) {
        PackagePlan pkg = store.getPackagePlans().get(id);
        if (pkg == null) {
            return false;
        }
        pkg.setStatus(PackagePlan.PackageStatus.INACTIVE);
        pkg.setUpdateTime(LocalDate.now());
        return true;
    }
}
