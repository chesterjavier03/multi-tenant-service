package com.dealersautocenter.paymentservice.dto;

import com.dealersautocenter.paymentservice.enums.PaymentMethod;
import com.dealersautocenter.paymentservice.enums.PaymentStatus;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import lombok.Builder;
import lombok.Data;

/**
 * @author chesterjavier
 * @Date 11/13/25
 */
@Data
@Builder
@JsonInclude(Include.NON_ABSENT)
public class PaymentResponse {

  private UUID id;
  private UUID dealerId;
  private BigDecimal amount;
  private PaymentMethod method;
  private PaymentStatus status;
  private String requestId;
  private Instant createdAt;
  private Instant updatedAt;

}
