package com.dealersautocenter.inventoryservice.service.impl;

import com.dealersautocenter.inventoryservice.dto.VehiclesDto;
import com.dealersautocenter.inventoryservice.entity.Dealer;
import com.dealersautocenter.inventoryservice.entity.Vehicle;
import com.dealersautocenter.inventoryservice.enums.SubscriptionType;
import com.dealersautocenter.inventoryservice.enums.VehicleStatus;
import com.dealersautocenter.inventoryservice.repository.DealersRepository;
import com.dealersautocenter.inventoryservice.repository.VehiclesRepository;
import com.dealersautocenter.inventoryservice.service.IVehiclesService;
import com.dealersautocenter.inventoryservice.util.VehicleMapper;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;
import lombok.AllArgsConstructor;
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
public class VehiclesServiceImpl implements IVehiclesService {

  private VehiclesRepository vehiclesRepository;
  private DealersRepository dealersRepository;
  private VehicleMapper vehicleMapper;


  /**
   * Creates a new vehicle based on the given data.
   *
   * @param vehiclesDto The vehicle's data.
   * @return A ResponseEntity containing the created vehicle's data if the vehicle was created successfully, or a ResponseEntity with a status code of 400 if the vehicle data or TenantId is null, or a ResponseEntity with a status code of 404 if the dealer is not found, or a ResponseEntity with a status code of 409 if the dealer and Tenant Id mismatch.
   * @throws EntityNotFoundException If the dealer is not found with the given ID.
   * @throws IllegalArgumentException If the vehicle data or TenantId is null, or if the dealer and Tenant Id mismatch.
   */
  @Override
  @Transactional
  public VehiclesDto createVehicle(VehiclesDto vehiclesDto) {
    if (vehiclesDto == null) {
      throw new IllegalArgumentException("Vehicle data cannot be null");
    }

    Dealer dealer = dealersRepository.findById(vehiclesDto.getDealer().getId())
        .orElseThrow(() -> new EntityNotFoundException("Dealer not found with id: " + vehiclesDto.getDealer().getId().toString()));

    if (!dealer.getTenantId().equals(vehiclesDto.getTenantId())) {
      throw new IllegalArgumentException("Dealer and Tenant Id mismatch");
    }

    Vehicle vehicle = vehicleMapper.toEntity(vehiclesDto);
    vehicle.setDealer(dealer);

//    vehicle.setCreatedAt(LocalDateTime.now());
//    vehicle.setUpdatedAt(LocalDateTime.now());

    Vehicle savedVehicle = vehiclesRepository.save(vehicle);

    return VehicleMapper.toDto(savedVehicle);
  }

  /**
   * Retrieves a vehicle by ID.
   *
   * @param id The vehicle's ID.
   * @param tenantId The tenant ID of the vehicle.
   * @return A ResponseEntity containing the vehicle's details if the vehicle is retrieved successfully, or a ResponseEntity with a status code of 400 if the tenant ID is invalid, or a ResponseEntity with a status code of 404 if the vehicle is not found.
   * @throws EntityNotFoundException If the vehicle is not found with the given ID.
   * @throws IllegalArgumentException If the dealer and Tenant Id mismatch.
   */
  @Override
  public VehiclesDto getVehicleById(UUID id, String tenantId) {
    Vehicle vehicle = vehiclesRepository.findById(id)
        .orElseThrow(() -> new EntityNotFoundException("Vehicle not found with id: " + id));

    if(!vehicle.getTenantId().equals(tenantId)){
      throw new IllegalArgumentException("Dealer and Tenant Id mismatch");
    }

    return VehicleMapper.toDto(vehicle);
  }

  /**
   * Updates a vehicle with the given details.
   *
   * @param vehiclesDto The vehicle's details.
   * @return A boolean indicating whether the vehicle was updated successfully.
   * @throws IllegalArgumentException If the vehicle data or TenantId is null.
   * @throws RuntimeException If the vehicle does not belong to the specified tenant, or if the vehicle cannot be assigned to a dealer from a different tenant.
   */
  @Override
  @Transactional
  public Boolean updateVehicleDetails(VehiclesDto vehiclesDto) {
    if (vehiclesDto == null || vehiclesDto.getTenantId() == null) {
      throw new IllegalArgumentException("Vehicle data and TenantId cannot be null");
    }

    Vehicle existingVehicle = vehiclesRepository.findById(vehiclesDto.getId())
        .orElseThrow(() -> new EntityNotFoundException("Vehicle not found with id: " + vehiclesDto.getId()));

    if (!existingVehicle.getTenantId().equals(vehiclesDto.getTenantId())) {
      throw new RuntimeException("Vehicle does not belong to the specified tenant");
    }

    if (vehiclesDto.getDealer() != null && vehiclesDto.getDealer().getId() != null) {
      Dealer newDealer = dealersRepository.findById(vehiclesDto.getDealer().getId())
          .orElseThrow(() -> new EntityNotFoundException("Dealer not found with id: " + vehiclesDto.getDealer().getId()));
      
      if (!newDealer.getTenantId().equals(vehiclesDto.getTenantId())) {
        throw new RuntimeException("Cannot assign vehicle to a dealer from a different tenant");
      }
      existingVehicle.setDealer(newDealer);
    }

    existingVehicle.setModel(vehiclesDto.getModel());
    existingVehicle.setStatus(vehiclesDto.getStatus());
    existingVehicle.setPrice(vehiclesDto.getPrice());
//    existingVehicle.setUpdatedAt(LocalDateTime.now());

    vehiclesRepository.save(existingVehicle);
    return true;
  }

  /**
   * Deletes a vehicle with the given ID.
   *
   * @param id The vehicle's ID.
   * @param tenantId The tenant ID of the vehicle.
   * @return A boolean indicating whether the vehicle was deleted successfully.
   * @throws EntityNotFoundException If the vehicle was not found.
   * @throws IllegalArgumentException If the tenant ID does not match the vehicle's tenant ID.
   */
  @Override
  public Boolean deleteVehicle(UUID id, String tenantId) {
    Vehicle vehicle = vehiclesRepository.findById(id)
        .orElseThrow(() -> new EntityNotFoundException("Vehicle not found"));

    if(!vehicle.getTenantId().equals(tenantId)){
      throw new IllegalArgumentException("Dealer and Tenant Id mismatch");
    }

    vehiclesRepository.delete(vehicle);
    return true;
  }

  /**
   * Retrieves a list of vehicles based on the given filters.
   *
   * @param tenantId The tenant ID of the vehicles.
   * @param model The model of the vehicles.
   * @param status The status of the vehicles.
   * @param priceMin The minimum price of the vehicles.
   * @param priceMax The maximum price of the vehicles.
   * @param subscription The subscription type of the vehicles.
   * @param pageable The page and size options.
   * @param sort The sort options.
   * @return A ResponseEntity containing a list of vehicles.
   */
  public Page<VehiclesDto> listVehicles(
      String tenantId,
      String model,
      VehicleStatus status,
      BigDecimal priceMin,
      BigDecimal priceMax,
      String subscription,
      Pageable pageable,
      Sort sort) {

    Pageable effectivePageable = pageable;
    if (sort != null && sort.isSorted()) {
      effectivePageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), sort);
    }

    if ("PREMIUM".equalsIgnoreCase(subscription)) {
      Page<Vehicle> vehiclesPage = vehiclesRepository.findPremiumByTenantAndFilters(
          model, status, priceMin, priceMax, effectivePageable);

      vehiclesPage.stream().forEach(vehicle -> {
        if(!vehicle.getTenantId().equals(tenantId)){
          throw new IllegalArgumentException("Dealer and Tenant Id mismatch");
        }
      });

      return vehiclesPage.map(VehicleMapper::toDto);
    } else {
      Page<Vehicle> vehiclesPage = vehiclesRepository.findByTenantAndFilters(
          model, status, priceMin, priceMax, effectivePageable);

      vehiclesPage.stream().forEach(vehicle -> {
        if(!vehicle.getTenantId().equals(tenantId)){
          throw new IllegalArgumentException("Dealer and Tenant Id mismatch");
        }
      });

      return vehiclesPage.map(VehicleMapper::toDto);
    }
  }

  /**
   * Retrieves a list of vehicles based on the given subscription type.
   *
   * @param subscriptionType The subscription type of the vehicle.
   * @param tenantId The tenant ID of the vehicle.
   * @return A ResponseEntity containing a list of vehicles.
   */
  @Override
  public Page<VehiclesDto> getVehicleBySubscription(SubscriptionType subscriptionType,
      String tenantId) {

    Pageable effectivePageable = PageRequest.of(0, 10);

    Page<Vehicle> vehiclesPage = vehiclesRepository.findPremiumByTenant(
        subscriptionType, tenantId, effectivePageable);

    vehiclesPage.stream().forEach(vehicle -> {
      if(!vehicle.getTenantId().equals(tenantId)){
        throw new IllegalArgumentException("Dealer and Tenant Id mismatch");
      }
    });
    return vehiclesPage.map(VehicleMapper::toDto);
  }
}
