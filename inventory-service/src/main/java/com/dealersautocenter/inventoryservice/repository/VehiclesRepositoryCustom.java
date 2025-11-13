package com.dealersautocenter.inventoryservice.repository;

import com.dealersautocenter.inventoryservice.entity.Vehicle;
import com.dealersautocenter.inventoryservice.enums.SubscriptionType;
import com.dealersautocenter.inventoryservice.enums.VehicleStatus;
import java.math.BigDecimal;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * @author chesterjavier
 * @Date 11/10/25
 */
public interface VehiclesRepositoryCustom {

  Page<Vehicle> findByTenantAndFilters(
      String model,
      VehicleStatus status,
      BigDecimal priceMin,
      BigDecimal priceMax,
      Pageable pageable);

  Page<Vehicle> findPremiumByTenantAndFilters(
      String model,
      VehicleStatus status,
      BigDecimal priceMin,
      BigDecimal priceMax,
      Pageable pageable);

  Page<Vehicle> findPremiumByTenant(
      SubscriptionType subscriptionType,
      String tenantId,
      Pageable pageable);
}
