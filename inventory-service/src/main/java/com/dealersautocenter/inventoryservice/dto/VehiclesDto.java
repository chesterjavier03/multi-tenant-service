package com.dealersautocenter.inventoryservice.dto;

import com.dealersautocenter.inventoryservice.enums.VehicleStatus;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import java.math.BigDecimal;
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
public class VehiclesDto {

  private UUID id;
  private String tenantId;
  private DealersDto dealer;
  private String model;
  private BigDecimal price;
  private VehicleStatus status;

}
