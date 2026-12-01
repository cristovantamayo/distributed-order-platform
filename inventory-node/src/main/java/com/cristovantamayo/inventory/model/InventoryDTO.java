package com.cristovantamayo.inventory.model;

import java.math.BigDecimal;

public record InventoryDTO(
        String productId,
        BigDecimal availableQuantity,
        BigDecimal reservedQuantity
) {
}
