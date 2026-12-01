package com.cristovantamayo.inventory.repository;

import com.cristovantamayo.inventory.repository.entities.InventoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;


public interface InventoryRepository  extends JpaRepository<InventoryEntity, String> {}
