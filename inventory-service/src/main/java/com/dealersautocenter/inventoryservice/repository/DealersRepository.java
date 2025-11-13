package com.dealersautocenter.inventoryservice.repository;

import com.dealersautocenter.inventoryservice.entity.Dealer;
import jakarta.transaction.Transactional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Repository;

/**
 * @author chesterjavier
 * @Date 11/10/25
 */
@Repository
public interface DealersRepository extends JpaRepository<Dealer, UUID>, DealersRepositoryCustom {

  @Transactional
  @Modifying
  void deleteById(UUID id);

  Page<Dealer> findByTenantId(String tenantId, Pageable pageable);

}
