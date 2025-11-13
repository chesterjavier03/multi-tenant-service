package com.dealersautocenter.inventoryservice.repository;

import com.dealersautocenter.inventoryservice.entity.Dealer;
import java.util.List;
import java.util.Optional;

/**
 * @author chesterjavier
 * @Date 11/11/25
 */
public interface DealersRepositoryCustom {

  Optional<Dealer> findByEmail(String email);
  
  List<Object[]> countDealersBySubscriptionType();
  
  List<Object[]> countDealersBySubscriptionTypeAndTenantId(Long tenantId);
}
