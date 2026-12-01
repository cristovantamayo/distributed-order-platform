package com.cristovantamayo.inventory.repository.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@Entity
@Table(name = "INVENTORY")
public class InventoryEntity {

    @Id
    @Column(name= "PRODUCT_ID", updatable = false, nullable = false)
    private String id;

    @Column(name = "AVAILABLE_QUANTITY")
    private BigDecimal availableQuantity;

    @Column(name = "RESERVED_QUANTITY")
    private BigDecimal reservedQuantity;
}
