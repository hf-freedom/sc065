package com.fresh.service;

import com.fresh.entity.Product;
import com.fresh.store.InMemoryStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ProductService {

    @Autowired
    private InMemoryStore store;

    public List<Product> getAllProducts() {
        return store.getAllProducts();
    }

    public Optional<Product> getProductById(String id) {
        return Optional.ofNullable(store.getProducts().get(id));
    }

    public List<Product> getProductsByCategory(String category) {
        return store.getAllProducts().stream()
                .filter(p -> category.equals(p.getCategory()))
                .collect(Collectors.toList());
    }

    public Product createProduct(Product product) {
        String id = store.generateProductId();
        product.setId(id);
        product.setCreateTime(LocalDate.now());
        product.setUpdateTime(LocalDate.now());
        store.getProducts().put(id, product);
        return product;
    }

    public Optional<Product> updateProduct(String id, Product productDetails) {
        Product product = store.getProducts().get(id);
        if (product == null) {
            return Optional.empty();
        }
        
        product.setName(productDetails.getName());
        product.setCategory(productDetails.getCategory());
        product.setPrice(productDetails.getPrice());
        product.setUnit(productDetails.getUnit());
        product.setWeighingType(productDetails.getWeighingType());
        product.setShelfLifeDays(productDetails.getShelfLifeDays());
        product.setAlternativeProductIds(productDetails.getAlternativeProductIds());
        product.setUpdateTime(LocalDate.now());
        
        return Optional.of(product);
    }

    public boolean deleteProduct(String id) {
        return store.getProducts().remove(id) != null;
    }

    public List<Product> getAlternativeProducts(String productId) {
        Product product = store.getProducts().get(productId);
        if (product == null || product.getAlternativeProductIds() == null) {
            return Collections.emptyList();
        }
        
        return product.getAlternativeProductIds().stream()
                .map(store.getProducts()::get)
                .filter(p -> p != null)
                .collect(Collectors.toList());
    }
}
