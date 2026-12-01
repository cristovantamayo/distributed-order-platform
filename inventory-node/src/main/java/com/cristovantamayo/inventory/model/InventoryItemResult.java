package com.cristovantamayo.inventory.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.ToString;

import java.math.BigDecimal;
import java.util.List;

public class InventoryItemResult {
    private List<Items> items;

    @Getter
    @ToString
    @AllArgsConstructor
    @Builder
    public static class Items {
        private String productId;
        private BigDecimal quantity;
    }
}
