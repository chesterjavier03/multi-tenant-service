package com.dealersautocenter.inventoryservice.service;

import com.dealersautocenter.inventoryservice.dto.VehiclesDto;
import com.dealersautocenter.inventoryservice.enums.SubscriptionType;
import com.dealersautocenter.inventoryservice.enums.VehicleStatus;
import java.math.BigDecimal;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

/**
 * @author chesterjavier
 * @Date 11/10/25
 */
public interface IVehiclesService {

  VehiclesDto createVehicle(VehiclesDto vehiclesDto);

  VehiclesDto getVehicleById(UUID id, String tenantId);
  
  Boolean updateVehicleDetails(VehiclesDto vehiclesDto);

  Boolean deleteVehicle(UUID id, String tenantId);
  
  Page<VehiclesDto> listVehicles(
      String tenantId,
      String model,
      VehicleStatus status,
      BigDecimal priceMin,
      BigDecimal priceMax,
      String subscription,
      Pageable pageable,
      Sort sort);

  Page<VehiclesDto> getVehicleBySubscription(SubscriptionType subscriptionType, String tenantId);
}
