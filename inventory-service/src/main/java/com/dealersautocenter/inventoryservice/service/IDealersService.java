package com.dealersautocenter.inventoryservice.service;

import com.dealersautocenter.inventoryservice.dto.DealersDto;
import com.dealersautocenter.inventoryservice.enums.SubscriptionType;
import java.util.Map;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

/**
 * @author chesterjavier
 * @Date 11/10/25
 */
public interface IDealersService {

  DealersDto createDealer(DealersDto dealersDto);

  DealersDto fetchDealerDetails(UUID id, String tenantId);

  Boolean updateDealerDetails(DealersDto dealersDto);

  Boolean deleteDealer(UUID dealerId, String tenantId);

  Page<DealersDto> listDealers(String tenantId, Pageable pageable, Sort sort);
  
  /**
   * Counts the number of dealers by their subscription type.
   * If tenantId is provided, counts only for that specific tenant.
   * If tenantId is null, counts across all tenants.
   *
   * @param tenantId Optional tenant ID to filter by specific tenant
   * @return A map with subscription types as keys and counts as values
   */
  Map<SubscriptionType, Long> countBySubscriptionType(String tenantId);
}
