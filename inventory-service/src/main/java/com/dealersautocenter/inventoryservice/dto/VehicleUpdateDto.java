package com.dealersautocenter.inventoryservice.dto;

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
@JsonInclude(Include.NON_ABSENT)
public class VehicleUpdateDto {

  private String model;
  private BigDecimal price;
  private String status;
  private UUID dealerId;

}
