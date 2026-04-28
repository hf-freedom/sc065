package com.fresh.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
public class Product {
    private String id;
    private String name;
    private String category;
    private BigDecimal price;
    private String unit;
    private WeighingType weighingType;
    private Integer shelfLifeDays;
    private List<String> alternativeProductIds;
    private LocalDate createTime;
    private LocalDate updateTime;

    public enum WeighingType {
        FIXED,
        WEIGHED
    }
}
