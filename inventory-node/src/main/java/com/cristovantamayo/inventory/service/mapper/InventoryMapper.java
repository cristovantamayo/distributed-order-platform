package com.cristovantamayo.inventory.service.mapper;

import com.cristovantamayo.inventory.model.InventoryDTO;
import com.cristovantamayo.inventory.repository.entities.InventoryEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface InventoryMapper {

    @Mapping(source = "productId", target = "id")
    InventoryEntity toEntity(InventoryDTO inventoryDTO);

    @Mapping(source = "id", target = "productId")
    InventoryDTO toDTO(InventoryEntity inventoryEntity);
}
