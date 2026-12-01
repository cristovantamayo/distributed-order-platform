package com.cristovantamayo.inventory.service;

import com.cristovantamayo.inventory.model.InventoryDTO;
import com.cristovantamayo.inventory.repository.InventoryRepository;
import com.cristovantamayo.inventory.repository.entities.InventoryEntity;
import com.cristovantamayo.inventory.service.mapper.InventoryMapper;
import com.cristovantamayo.shared.events.InventoryResultEvent;
import com.cristovantamayo.shared.events.InventoryResultStatus;
import com.cristovantamayo.shared.events.OrderCreatedEvent;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@AllArgsConstructor
public class InventoryServiceImpl implements InventoryService {

    private final InventoryRepository repository;
    private final InventoryEventProducer eventProducer;
    private final InventoryMapper mapper;

    @Override
    public List<InventoryDTO> saveInventory(List<InventoryDTO> inventoryDTOs) {
        List<InventoryEntity> entities = inventoryDTOs.stream()
                .map(mapper::toEntity)
                .toList();

        List<InventoryEntity> savedEntities = repository.saveAll(entities);

        return savedEntities.stream()
                .map(mapper::toDTO)
                .toList();
    }

    @Override
    public void sendOrchestratorMessage(OrderCreatedEvent event, UUID traceId) {
        eventProducer.publishInventoryResult(buildInventoryResultEvent(event), traceId);
    }

    private InventoryResultEvent buildInventoryResultEvent(OrderCreatedEvent event) {
        BigDecimal totalAmount = event.items().stream()
                .map(item -> item.unitPrice().multiply(item.quantity()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return InventoryResultEvent.builder()
                .status(InventoryResultStatus.INVENTORY_RESERVED)
                .orderId(event.orderId())
                .amount(totalAmount)
                .build();
    }
}
