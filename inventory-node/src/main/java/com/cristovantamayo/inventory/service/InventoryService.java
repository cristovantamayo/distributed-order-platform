package com.cristovantamayo.inventory.service;

import com.cristovantamayo.inventory.model.InventoryDTO;
import com.cristovantamayo.shared.events.OrderCreatedEvent;

import java.util.List;
import java.util.UUID;

public interface InventoryService {
    List<InventoryDTO> saveInventory(List<InventoryDTO> inventoryDTO);
    void sendOrchestratorMessage(OrderCreatedEvent event, UUID traceId);
}
