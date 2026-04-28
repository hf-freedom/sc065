package com.fresh.controller;

import com.fresh.entity.PackagePlan;
import com.fresh.service.PackageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/packages")
@CrossOrigin(origins = "*")
public class PackageController {

    @Autowired
    private PackageService packageService;

    @GetMapping
    public List<PackagePlan> getAllPackages() {
        return packageService.getAllPackages();
    }

    @GetMapping("/active")
    public List<PackagePlan> getActivePackages() {
        return packageService.getActivePackages();
    }

    @GetMapping("/{id}")
    public ResponseEntity<PackagePlan> getPackageById(@PathVariable String id) {
        return packageService.getPackageById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public PackagePlan createPackage(@RequestBody PackagePlan pkg) {
        return packageService.createPackage(pkg);
    }

    @PutMapping("/{id}")
    public ResponseEntity<PackagePlan> updatePackage(
            @PathVariable String id,
            @RequestBody PackagePlan pkgDetails) {
        return packageService.updatePackage(id, pkgDetails)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePackage(@PathVariable String id) {
        if (packageService.deletePackage(id)) {
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.notFound().build();
    }
}
