package com.dealersautocenter.inventoryservice.dto;

import com.dealersautocenter.inventoryservice.entity.Vehicle;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import java.util.List;
import lombok.Builder;
import lombok.Data;

/**
 * @author chesterjavier
 * @Date 11/10/25
 */
@Data
@Builder
@JsonInclude(Include.NON_ABSENT)
public class DealerUpdateDto {

  private String name;
  private String email;
  private String subscriptionType;
  private List<Vehicle> vehicles;

}
