package com.dealersautocenter.inventoryservice.dto;

import com.dealersautocenter.inventoryservice.enums.SubscriptionType;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import java.util.List;
import java.util.UUID;
import lombok.Builder;
import lombok.Data;

/**
 * @author chesterjavier
 * @Date 11/10/25
 */
@Data
@Builder
@JsonInclude(Include.NON_ABSENT)
public class DealersDto {

  private UUID id;
  private String tenantId;
  private String name;
  private String email;
  private SubscriptionType subscriptionType;
  private List<VehiclesDto> vehicles;

}
