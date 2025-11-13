package com.dealersautocenter.inventoryservice.util;

import com.dealersautocenter.inventoryservice.dto.VehiclesDto;
import com.dealersautocenter.inventoryservice.entity.Vehicle;
import org.springframework.stereotype.Component;

/**
 * @author chesterjavier
 * @Date 11/10/25
 */
@Component
public class VehicleMapper {

  public static VehiclesDto toDto(Vehicle vehicle) {
    if (vehicle == null) {
      return null;
    }
    return VehiclesDto.builder()
        .id(vehicle.getId())
        .tenantId(vehicle.getTenantId())
        .model(vehicle.getModel())
        .status(vehicle.getStatus())
        .price(vehicle.getPrice())
        .build();
  }

  public Vehicle toEntity(VehiclesDto vehiclesDto) {
    if (vehiclesDto == null) {
      return null;
    }

    return Vehicle.builder()
        .id(vehiclesDto.getId())
        .tenantId(vehiclesDto.getTenantId())
        .model(vehiclesDto.getModel())
        .status(vehiclesDto.getStatus())
        .price(vehiclesDto.getPrice())
        .build();
  }
}
