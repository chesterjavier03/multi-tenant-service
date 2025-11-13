package com.dealersautocenter.inventoryservice.controller;

import com.dealersautocenter.inventoryservice.dto.ResponseDto;
import com.dealersautocenter.inventoryservice.dto.VehicleUpdateDto;
import com.dealersautocenter.inventoryservice.dto.VehiclesDto;
import com.dealersautocenter.inventoryservice.enums.SubscriptionType;
import com.dealersautocenter.inventoryservice.enums.VehicleStatus;
import com.dealersautocenter.inventoryservice.service.IVehiclesService;
import jakarta.persistence.EntityNotFoundException;
import java.math.BigDecimal;
import java.net.URI;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

/**
 * @author chesterjavier
 * @Date 11/10/25
 */
@RestController
@RequestMapping("/api/vehicles")
@RequiredArgsConstructor
@Slf4j
public class VehiclesController {

  private final IVehiclesService vehiclesService;

  /**
   * Creates a vehicle with the given details.
   *
   * @param vehicleDto The vehicle's details.
   * @return A ResponseEntity with a status code of 201 if the vehicle is created successfully, or a ResponseEntity with a status code of 400 if the tenant ID is invalid, or a ResponseEntity with a status code of 404 if the dealer is not found, or a ResponseEntity with a status code of 500 if an internal server error occurs.
   */
  @PostMapping
  public ResponseEntity<ResponseDto<VehiclesDto>> createVehicle(
      @RequestHeader("X-Tenant-Id") String tenantId,
      @RequestBody VehiclesDto vehicleDto) {
    try {

      vehicleDto.setTenantId(tenantId);

      VehiclesDto createdVehicle = vehiclesService.createVehicle(vehicleDto);

      if (createdVehicle == null) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .body(ResponseDto.<VehiclesDto>builder()
            .statusCode(HttpStatus.BAD_REQUEST.value())
            .statusMessage("Failed to create dealer")
            .build());
      }

      URI location = ServletUriComponentsBuilder
          .fromCurrentRequest()
          .path("/{id}")
          .buildAndExpand(createdVehicle.getId())
          .toUri();

      return ResponseEntity.created(location)
          .body(ResponseDto.<VehiclesDto>builder()
          .statusCode(HttpStatus.CREATED.value())
          .statusMessage("Vehicle created successfully")
          .data(createdVehicle)
          .build());
      
    } catch (NumberFormatException e) {
      return ResponseEntity.badRequest()
          .body(ResponseDto.<VehiclesDto>builder()
              .statusCode(HttpStatus.BAD_REQUEST.value())
              .statusMessage("Invalid tenant ID format")
              .build());
    } catch (EntityNotFoundException e) {
      return ResponseEntity.status(HttpStatus.NOT_FOUND)
          .body(ResponseDto.<VehiclesDto>builder()
              .statusCode(HttpStatus.NOT_FOUND.value())
              .statusMessage(e.getMessage())
              .build());
    } catch (IllegalArgumentException e) {
      return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ResponseDto.<VehiclesDto>builder()
          .statusCode(HttpStatus.BAD_REQUEST.value())
          .statusMessage(e.getMessage())
          .build());
    } catch (Exception e) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(ResponseDto.<VehiclesDto>builder()
                .statusCode(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .statusMessage("Failed to create vehicle: " + e.getMessage())
                .build());
    }
  }

  /**
   * Get a vehicle by ID.
   *
   * @param id The vehicle's ID.
   * @return A ResponseEntity with a status code of 200 and a message if the vehicle is retrieved successfully,
   *          or a ResponseEntity with a status code of 400 if the tenant ID is invalid, or a ResponseEntity with a status code of 404 if
   *          the vehicle is not found.
   */
  @GetMapping("/{id}")
  public ResponseEntity<ResponseDto<VehiclesDto>> getVehicleById(
      @RequestHeader("X-Tenant-Id") String tenantId,
      @PathVariable UUID id) {
    try {
      VehiclesDto vehicle = vehiclesService.getVehicleById(id, tenantId);
      
      return ResponseEntity.ok(ResponseDto.<VehiclesDto>builder()
          .statusCode(200)
          .statusMessage("Vehicle retrieved successfully")
          .data(vehicle)
          .build());
          
    } catch (NumberFormatException e) {
      return ResponseEntity.badRequest().body(ResponseDto.<VehiclesDto>builder()
          .statusCode(400)
          .statusMessage("Invalid tenant ID format")
          .build());
    } catch (IllegalArgumentException e) {
      return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ResponseDto.<VehiclesDto>builder()
          .statusCode(HttpStatus.BAD_REQUEST.value())
          .statusMessage(e.getMessage())
          .build());
    } catch (RuntimeException e) {
      return ResponseEntity.status(404).body(ResponseDto.<VehiclesDto>builder()
          .statusCode(404)
          .statusMessage(e.getMessage())
          .build());
    }
  }

  /**
   * Retrieves a list of vehicles based on the given filters.
   *
   * @param model The model of the vehicle.
   * @param status The status of the vehicle.
   * @param priceMin The minimum price of the vehicle.
   * @param priceMax The maximum price of the vehicle.
   * @param subscription The subscription type of the vehicle.
   * @param pageable The page and size options.
   * @param sort The sort options.
   * @return A ResponseEntity containing a list of vehicles.
   */
  @GetMapping("/list")
  public ResponseEntity<ResponseDto<Page<VehiclesDto>>> listVehicles(
      @RequestHeader("X-Tenant-Id") String tenantId,
      @RequestParam(required = false) String model,
      @RequestParam(required = false) VehicleStatus status,
      @RequestParam(required = false) BigDecimal priceMin,
      @RequestParam(required = false) BigDecimal priceMax,
      @RequestParam(required = false) String subscription,
      Pageable pageable, 
      Sort sort) {
    
    try {
      Page<VehiclesDto> vehiclesPage = vehiclesService.listVehicles(
          tenantId,
          model,
          status, 
          priceMin, 
          priceMax, 
          subscription,
          pageable, 
          sort
      );
      
      return ResponseEntity.ok(ResponseDto.<Page<VehiclesDto>>builder()
          .statusCode(200)
          .statusMessage("Vehicles retrieved successfully")
          .data(vehiclesPage)
          .build());
          
    } catch (NumberFormatException e) {
      return ResponseEntity.badRequest().body(ResponseDto.<Page<VehiclesDto>>builder()
          .statusCode(400)
          .statusMessage("Invalid tenant ID format")
          .build());
    } catch (IllegalArgumentException e) {
      return ResponseEntity.status(HttpStatus.BAD_REQUEST)
          .body(ResponseDto.<Page<VehiclesDto>>builder()
          .statusCode(HttpStatus.BAD_REQUEST.value())
          .statusMessage(e.getMessage())
          .build());
    } catch (Exception e) {
      return ResponseEntity.status(500).body(ResponseDto.<Page<VehiclesDto>>builder()
          .statusCode(500)
          .statusMessage("Error retrieving vehicles: " + e.getMessage())
          .build());
    }
  }

  /**
   * Updates a vehicle with the given details.
   *
   * @param id The vehicle's ID.
   * @param vehicleUpdateDto The vehicle's details.
   * @return A ResponseEntity containing the updated vehicle if the update is successful, or a ResponseEntity with a status code of 400 if the tenant ID is invalid, or a ResponseEntity with a status code of 404 if the vehicle is not found, or a ResponseEntity with a status code of 500 if an internal server error occurs.
   */
  @PatchMapping("/{id}")
  public ResponseEntity<ResponseDto<VehiclesDto>> updateVehicle(
      @RequestHeader("X-Tenant-Id") String tenantId,
      @PathVariable UUID id,
      @RequestBody VehicleUpdateDto vehicleUpdateDto) {
    
    try {
      VehiclesDto existingVehicle = vehiclesService.getVehicleById(id, tenantId);
      
      existingVehicle.setModel(vehicleUpdateDto.getModel());
      existingVehicle.setPrice(vehicleUpdateDto.getPrice());
      existingVehicle.setTenantId(tenantId);

      if (vehicleUpdateDto.getStatus() != null) {
        existingVehicle.setStatus(VehicleStatus.valueOf(vehicleUpdateDto.getStatus()));
      }
      
      Boolean isUpdated = vehiclesService.updateVehicleDetails(existingVehicle);
      
      if (Boolean.TRUE.equals(isUpdated)) {
        VehiclesDto updatedVehicle = vehiclesService.getVehicleById(id, tenantId);
        return ResponseEntity.ok(ResponseDto.<VehiclesDto>builder()
            .statusCode(200)
            .statusMessage("Vehicle updated successfully")
            .data(updatedVehicle)
            .build());
      } else {
        return ResponseEntity.status(500).body(ResponseDto.<VehiclesDto>builder()
            .statusCode(500)
            .statusMessage("Failed to update vehicle")
            .build());
      }
      
    } catch (NumberFormatException e) {
      return ResponseEntity.badRequest().body(ResponseDto.<VehiclesDto>builder()
          .statusCode(400)
          .statusMessage("Invalid tenant ID format")
          .build());
    } catch (IllegalArgumentException e) {
      return ResponseEntity.status(HttpStatus.BAD_REQUEST)
          .body(ResponseDto.<VehiclesDto>builder()
              .statusCode(HttpStatus.BAD_REQUEST.value())
              .statusMessage(e.getMessage())
              .build());
    } catch (RuntimeException e) {
      return ResponseEntity.status(404).body(ResponseDto.<VehiclesDto>builder()
          .statusCode(404)
          .statusMessage(e.getMessage())
          .build());
    }
  }

  /**
   * Deletes a vehicle by ID.
   *
   * @param id The vehicle's ID.
   * @return A ResponseEntity with a status code of 200 and a message if the vehicle is deleted successfully,
   *          or a ResponseEntity with a status code of 400 if the tenant ID is invalid, or a ResponseEntity with a status code of 404 if the vehicle is not found,
   *          or a ResponseEntity with a status code of 500 if an internal server error occurs.
   */
  @DeleteMapping("/{id}")
  public ResponseEntity<ResponseDto<Void>> deleteVehicle(
      @RequestHeader("X-Tenant-Id") String tenantId,
      @PathVariable UUID id) {
    
    try {

      Boolean isDeleted = vehiclesService.deleteVehicle(id, tenantId);

      if (isDeleted) {
        return ResponseEntity.ok(ResponseDto.<Void>builder()
            .statusCode(HttpStatus.OK.value())
            .statusMessage("Vehicle deleted successfully")
            .build());
      }

      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
          .body(ResponseDto.<Void>builder()
          .statusCode(HttpStatus.INTERNAL_SERVER_ERROR.value())
          .statusMessage("Failed to delete vehicle")
          .build());

    } catch (NumberFormatException e) {
      return ResponseEntity.badRequest().body(ResponseDto.<Void>builder()
          .statusCode(HttpStatus.BAD_REQUEST.value())
          .statusMessage("Invalid tenant ID format")
          .build());
    } catch (IllegalArgumentException e) {
      return ResponseEntity.status(HttpStatus.BAD_REQUEST)
          .body(ResponseDto.<Void>builder()
              .statusCode(HttpStatus.BAD_REQUEST.value())
              .statusMessage(e.getMessage())
              .build());
    } catch (RuntimeException e) {
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ResponseDto.<Void>builder()
          .statusCode(HttpStatus.INTERNAL_SERVER_ERROR.value())
          .statusMessage(e.getMessage())
          .build());
    }
  }

/**
 * Retrieves a page of vehicles with the given subscription type.
 *
 * @param tenantId The dealer's tenant ID.
 * @param subscriptionType The subscription type.
 * @return A ResponseEntity with a status code of 200 and a page of vehicles if the subscription type is not empty, or a ResponseEntity with a status code of 400 if the subscription type is empty, or a ResponseEntity with a status code of 500 if an internal server error occurs.
 */
  @GetMapping("/type")
  public ResponseEntity<ResponseDto<Page<VehiclesDto>>> getVehicleBySubscription(
      @RequestHeader("X-Tenant-Id") String tenantId,
      @RequestParam("subscription") SubscriptionType subscriptionType) {

    try {
      if(subscriptionType.name().isEmpty()) {
        return ResponseEntity.badRequest().body(ResponseDto.<Page<VehiclesDto>>builder()
            .statusCode(HttpStatus.BAD_REQUEST.value())
            .statusMessage("Subscription type is required")
            .build());
      }

      Page<VehiclesDto> vehiclesPage = vehiclesService.getVehicleBySubscription(subscriptionType, tenantId);

      return ResponseEntity.ok(ResponseDto.<Page<VehiclesDto>>builder()
          .statusCode(HttpStatus.OK.value())
          .statusMessage("Vehicles retrieved successfully")
          .data(vehiclesPage)
          .build());
    } catch (IllegalArgumentException e) {
      return ResponseEntity.status(HttpStatus.BAD_REQUEST)
          .body(ResponseDto.<Page<VehiclesDto>>builder()
              .statusCode(HttpStatus.BAD_REQUEST.value())
              .statusMessage(e.getMessage())
              .build());
    } catch (Exception e) {
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ResponseDto.<Page<VehiclesDto>>builder()
          .statusCode(HttpStatus.INTERNAL_SERVER_ERROR.value())
          .statusMessage(e.getMessage())
          .build());
    }
  }
}
