package com.cristovantamayo.inventory.controller;

import com.cristovantamayo.inventory.model.InventoryDTO;
import com.cristovantamayo.inventory.service.InventoryService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@AllArgsConstructor
@RequestMapping("/inventory")
public class InventoryController {

    private final InventoryService service;

    @GetMapping("/health")
    public String hello() {
        return "Inventory Resource is health";
    }

    ResponseEntity<List<InventoryDTO>> saveInventory(List<InventoryDTO> inventoryDTO) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.saveInventory(inventoryDTO));
    }
}
