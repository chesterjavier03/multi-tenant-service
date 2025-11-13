package com.dealersautocenter.inventoryservice.util;

import com.dealersautocenter.inventoryservice.dto.DealersDto;
import com.dealersautocenter.inventoryservice.dto.VehiclesDto;
import com.dealersautocenter.inventoryservice.entity.Dealer;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

/**
 * @author chesterjavier
 * @Date 11/10/25
 */
@Component
public class DealerMapper {

  public DealersDto toDto(Dealer dealer) {
    if (dealer == null) {
      return null;
    }

    return DealersDto.builder()
        .id(dealer.getId())
        .tenantId(dealer.getTenantId())
        .name(dealer.getName())
        .email(dealer.getEmail())
        .subscriptionType(dealer.getSubscriptionType())
        .build();
  }

  public Dealer toEntity(DealersDto dealersDto, Dealer dealer) {
    if (dealersDto == null || dealer == null) {
      return null;
    }

    dealer = Optional.ofNullable(dealer)
        .map(d -> {
          if (dealersDto.getName() != null) {
            d.setName(dealersDto.getName());
          }
          if (dealersDto.getEmail() != null) {
            d.setEmail(dealersDto.getEmail());
          }
          if (dealersDto.getSubscriptionType() != null) {
            d.setSubscriptionType(dealersDto.getSubscriptionType());
          }
          return d;
        })
        .orElse(null);
    return dealer;
  }
}
