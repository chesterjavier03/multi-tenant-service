package com.dealersautocenter.inventoryservice.service.impl;

import com.dealersautocenter.inventoryservice.dto.DealersDto;
import com.dealersautocenter.inventoryservice.entity.Dealer;
import com.dealersautocenter.inventoryservice.enums.SubscriptionType;
import com.dealersautocenter.inventoryservice.repository.DealersRepository;
import com.dealersautocenter.inventoryservice.service.IDealersService;
import com.dealersautocenter.inventoryservice.util.DealerMapper;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

/**
 * @author chesterjavier
 * @Date 11/10/25
 */
@Service
@AllArgsConstructor
@Slf4j
public class DealersServiceImpl implements IDealersService {

  private DealersRepository dealersRepository;
  private DealerMapper dealerMapper;

  @Override
  @Transactional
  public DealersDto createDealer(DealersDto dealersDto) {
    if (dealersDto == null) {
      throw new IllegalArgumentException("Dealer DTO cannot be null");
    }

    if (dealersDto.getEmail() != null) {
      Optional<Dealer> existingDealer = dealersRepository.findByEmail(dealersDto.getEmail());
      if (existingDealer.isPresent()) {
        if (!existingDealer.get().getTenantId().equals(dealersDto.getTenantId())) {
          throw new IllegalArgumentException("Dealer and Tenant Id mismatch");
        }
        throw new IllegalArgumentException("A dealer with this email already exists");
      }
    }
    
    try {
      Dealer dealer = Dealer.builder()
          .name(dealersDto.getName())
          .email(dealersDto.getEmail())
          .tenantId(dealersDto.getTenantId())
          .subscriptionType(dealersDto.getSubscriptionType())
          .build();

      Dealer savedDealer = dealersRepository.save(dealer);
      
      return dealerMapper.toDto(savedDealer);
    } catch (Exception e) {
      throw new RuntimeException("Failed to create dealer: " + e.getMessage(), e);
    }
  }

  @Override
  public DealersDto fetchDealerDetails(UUID id, String tenantId) {
    Dealer dealer = dealersRepository.findById(id)
        .orElseThrow(() -> new EntityNotFoundException("Dealer not found with id: " + id));

    if(!dealer.getTenantId().equals(tenantId)){
      throw new IllegalArgumentException("Dealer and Tenant Id mismatch");
    }

    return dealerMapper.toDto(dealer);
  }

  @Override
  public Boolean updateDealerDetails(DealersDto dealersDto) {
    log.info("Updating dealer details for {}", dealersDto.getId());
    Dealer dealer = dealersRepository.findById(dealersDto.getId())
        .orElseThrow(() -> new EntityNotFoundException("Dealer not found"));

    if(!dealer.getTenantId().equals(dealersDto.getTenantId())){
      throw new IllegalArgumentException("Dealer and Tenant Id mismatch");
    }
    dealerMapper.toEntity(dealersDto, dealer);
    dealersRepository.save(dealer);
    return true;
  }

  @Override
  public Page<DealersDto> listDealers(String tenantId, Pageable pageable, Sort sort) {
    Pageable page = pageable;
    if (sort != null && sort.isSorted()) {
      page = PageRequest.of(
          pageable.getPageNumber(),
          pageable.getPageSize(),
          sort
      );
    }
    Page<Dealer> dealerPage = dealersRepository.findAll(page);

    dealerPage.stream().forEach(dealer -> {
      if(!dealer.getTenantId().equals(tenantId)){
        throw new IllegalArgumentException("Dealer and Tenant Id mismatch");
      }
    });

    return dealerPage.map(dealerMapper::toDto);
  }

  @Override
  public Boolean deleteDealer(UUID dealerId, String tenantId) {
    Dealer dealer = dealersRepository.findById(dealerId)
        .orElseThrow(() -> new EntityNotFoundException("Dealer not found"));

    if(!dealer.getTenantId().equals(tenantId)){
      throw new IllegalArgumentException("Dealer and Tenant Id mismatch");
    }

    dealersRepository.delete(dealer);
    return true;
  }

  @Override
  public Map<SubscriptionType, Long> countBySubscriptionType(String tenantId) {
    Page<Dealer> dealers;

    Pageable effectivePageable = PageRequest.of(0, 10);

    if (tenantId != null) {
      dealers = dealersRepository.findByTenantId(tenantId, effectivePageable);

      if(dealers.isEmpty()){
        throw new IllegalArgumentException("No dealers found for tenantId: " + tenantId);
      }
    } else {
      dealers = dealersRepository.findAll(effectivePageable);
    }
    
    Map<SubscriptionType, Long> counts = new EnumMap<>(SubscriptionType.class);
    for (SubscriptionType type : SubscriptionType.values()) {
      counts.put(type, 0L);
    }
    
    for (Dealer dealer : dealers) {
      if(!dealer.getTenantId().equals(tenantId)){
        throw new IllegalArgumentException("Dealer and Tenant Id mismatch");
      }
      SubscriptionType type = dealer.getSubscriptionType();
      counts.put(type, counts.getOrDefault(type, 0L) + 1);
    }
    
    return counts;
  }

}
