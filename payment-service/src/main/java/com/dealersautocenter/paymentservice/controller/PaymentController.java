package com.dealersautocenter.paymentservice.controller;

import com.dealersautocenter.paymentservice.dto.PaymentInitiateRequest;
import com.dealersautocenter.paymentservice.dto.PaymentResponse;
import com.dealersautocenter.paymentservice.service.PaymentService;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author chesterjavier
 * @Date 11/13/25
 */
@RestController
@RequestMapping("/api/payment")
@RequiredArgsConstructor
public class PaymentController {

  private final PaymentService paymentService;

  @PostMapping("/initiate")
  public ResponseEntity<PaymentResponse> initiate(
      @RequestHeader(value = "X-Tenant-Id", required = false) String tenantId,
      @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey,
      @RequestBody PaymentInitiateRequest request) {

    if (tenantId == null || tenantId.isBlank()) {
      return ResponseEntity.badRequest().build();
    }

    if (idempotencyKey == null || idempotencyKey.isBlank()) {
      idempotencyKey = UUID.randomUUID().toString();
    }

    PaymentResponse response = paymentService.initiatePayment(tenantId, idempotencyKey, request);
    return ResponseEntity.status(HttpStatus.CREATED).body(response);
  }

  @GetMapping("/{id}")
  public ResponseEntity<PaymentResponse> getStatus(
      @RequestHeader(value = "X-Tenant-Id", required = false) String tenantId,
      @PathVariable UUID id) {

    if (tenantId == null || tenantId.isBlank()) {
      return ResponseEntity.badRequest().build();
    }

    PaymentResponse response = paymentService.getStatus(tenantId, id);
    return ResponseEntity.ok(response);
  }

}
