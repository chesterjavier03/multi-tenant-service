package com.dealersautocenter.paymentservice.dto;

import com.dealersautocenter.paymentservice.enums.PaymentMethod;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import java.math.BigDecimal;
import java.util.UUID;
import lombok.Builder;
import lombok.Data;

/**
 * @author chesterjavier
 * @Date 11/13/25
 */
@Data
@JsonInclude(Include.NON_ABSENT)
public class PaymentInitiateRequest {

  private UUID dealerId;
  private BigDecimal amount;
  private PaymentMethod method;

}
