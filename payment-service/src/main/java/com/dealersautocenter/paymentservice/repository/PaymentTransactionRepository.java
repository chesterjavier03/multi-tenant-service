package com.dealersautocenter.paymentservice.repository;

import com.dealersautocenter.paymentservice.entity.PaymentTransaction;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * @author chesterjavier
 * @Date 11/13/25
 */
public interface PaymentTransactionRepository extends JpaRepository<PaymentTransaction, UUID> {
  Optional<PaymentTransaction> findByRequestIdAndTenantId(String requestId, String tenantId);
  Optional<PaymentTransaction> findByIdAndTenantId(UUID id, String tenantId);
}
