package com.dealersautocenter.inventoryservice.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import org.springframework.http.HttpStatus;

/**
 * @author chesterjavier
 * @Date 11/10/25
 */
@Data
@Builder
@AllArgsConstructor
@JsonInclude(Include.NON_ABSENT)
public class ErrorResponseDto {

  private String apiPath;
  private HttpStatus errorCode;
  private String errorMessage;
  private LocalDateTime errorTime;

}
