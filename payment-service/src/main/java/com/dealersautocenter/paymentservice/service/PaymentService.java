package com.dealersautocenter.paymentservice.service;

import com.dealersautocenter.paymentservice.dto.PaymentInitiateRequest;
import com.dealersautocenter.paymentservice.dto.PaymentResponse;
import com.dealersautocenter.paymentservice.entity.PaymentTransaction;
import com.dealersautocenter.paymentservice.enums.PaymentStatus;
import com.dealersautocenter.paymentservice.repository.PaymentTransactionRepository;
import jakarta.transaction.Transactional;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.stereotype.Service;

/**
 * @author chesterjavier
 * @Date 11/13/25
 */
@Service
@RequiredArgsConstructor
public class PaymentService {

  private final PaymentTransactionRepository repository;
  private final TaskScheduler taskScheduler;

  @Transactional
  public PaymentResponse initiatePayment(String tenantId, String idempotencyKey, PaymentInitiateRequest req) {

    Optional<PaymentTransaction> existing = repository.findByRequestIdAndTenantId(idempotencyKey, tenantId);
    if (existing.isPresent()) {
      return toResponse(existing.get());
    }

    // 2️⃣ Create new payment
    PaymentTransaction tx = PaymentTransaction.builder()
        .tenantId(tenantId)
        .dealerId(req.getDealerId().toString())
        .amount(req.getAmount())
        .method(req.getMethod())
        .status(PaymentStatus.PENDING)
        .requestId(idempotencyKey)
        .build();

    PaymentTransaction saved = repository.save(tx);

    // 3️⃣ Schedule async update to SUCCESS
    taskScheduler.schedule(() -> {
      repository.findById(saved.getId()).ifPresent(p -> {
        if (p.getStatus() == PaymentStatus.PENDING) {
          p.setStatus(PaymentStatus.SUCCESS);
          repository.save(p);
        }
      });
    }, Instant.now().plusSeconds(5));

    return toResponse(saved);
  }

  public PaymentResponse getStatus(String tenantId, UUID id) {
    PaymentTransaction tx = repository.findByIdAndTenantId(id, tenantId)
        .orElseThrow(() -> new IllegalArgumentException("Transaction not found or cross-tenant access denied"));
    return toResponse(tx);
  }

  private PaymentResponse toResponse(PaymentTransaction tx) {
    return PaymentResponse.builder()
        .id(tx.getId())
        .dealerId(UUID.fromString(tx.getDealerId()))
        .amount(tx.getAmount())
        .method(tx.getMethod())
        .status(tx.getStatus())
        .requestId(tx.getRequestId())
        .createdAt(tx.getCreatedAt())
        .updatedAt(tx.getUpdatedAt())
        .build();
  }

}
