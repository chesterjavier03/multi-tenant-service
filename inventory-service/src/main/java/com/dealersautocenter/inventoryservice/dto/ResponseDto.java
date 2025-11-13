package com.dealersautocenter.inventoryservice.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

/**
 * @author chesterjavier
 * @Date 11/10/25
 */
@Data
@Builder
@AllArgsConstructor
@JsonInclude(Include.NON_ABSENT)
public class ResponseDto<T> {

  private Integer statusCode;
  private String statusMessage;
  private T data;

}
