package com.dealersautocenter.inventoryservice.controller;

import com.dealersautocenter.inventoryservice.dto.DealerUpdateDto;
import com.dealersautocenter.inventoryservice.dto.DealersDto;
import com.dealersautocenter.inventoryservice.dto.ResponseDto;
import com.dealersautocenter.inventoryservice.enums.SubscriptionType;
import com.dealersautocenter.inventoryservice.service.IDealersService;
import jakarta.persistence.EntityNotFoundException;
import java.net.URI;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

/**
 * @author chesterjavier
 * @Date 11/10/25
 */
@RestController
@RequestMapping("/api/dealers")
@RequiredArgsConstructor
@Slf4j
public class DealersController {

  private final IDealersService dealerService;

  /**
   * Create a dealer.
   *
   * @param dealersDto The dealer's data.
   * @return A ResponseEntity with a status code of 201 and a message if the dealer is created successfully,
   *          or a ResponseEntity with a status code of 400 if the tenant ID is invalid, or a ResponseEntity with a status code of 500 if
   *          the dealer creation fails.
   */
  @PostMapping
  public ResponseEntity<?> createDealer(
      @RequestHeader("X-Tenant-Id") String tenantId,
      @RequestBody DealersDto dealersDto) {
    try {
      dealersDto.setTenantId(tenantId);

      DealersDto createdDealer = dealerService.createDealer(dealersDto);

      if (createdDealer == null) {
        return ResponseEntity.badRequest().body(ResponseDto.builder()
            .statusCode(HttpStatus.BAD_REQUEST.value())
            .statusMessage("Failed to create dealer")
            .build());
      }

      URI location = ServletUriComponentsBuilder
          .fromCurrentRequest()
          .path("/{id}")
          .buildAndExpand(createdDealer.getId())
          .toUri();

      return ResponseEntity.created(location).body(ResponseDto.builder()
          .statusCode(HttpStatus.CREATED.value())
          .statusMessage("Dealer created successfully")
          .data(createdDealer)
          .build());
    } catch (IllegalArgumentException e) {
      return ResponseEntity.badRequest().body(ResponseDto.builder()
          .statusCode(HttpStatus.BAD_REQUEST.value())
          .statusMessage("Invalid tenant ID format")
          .build());
    } catch (Exception e) {
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ResponseDto.builder()
          .statusCode(HttpStatus.INTERNAL_SERVER_ERROR.value())
          .statusMessage("Failed to create dealer: " + e.getMessage())
          .build());
    }
  }

  /**
   * Fetches a dealer by ID.
   *
   * @param id The dealer's id.
   * @return A ResponseEntity with a status code of 200 and a message if the dealer is found, or a ResponseEntity with a status code of 404 if the dealer is not found.
   */
  @GetMapping("/{id}")
  public ResponseEntity<?> getDealerById(
      @RequestHeader("X-Tenant-Id") String tenantId,
      @PathVariable UUID id) {
    try {
      DealersDto dealersDto = dealerService.fetchDealerDetails(id, tenantId);

      if (dealersDto == null) {
        return ResponseEntity.notFound().build();
      }

      return ResponseEntity.ok(dealersDto);
    } catch (EntityNotFoundException e) {
      return ResponseEntity.notFound().build();
    } catch (IllegalArgumentException e) {
      return ResponseEntity.badRequest().body(ResponseDto.builder()
          .statusCode(HttpStatus.BAD_REQUEST.value())
          .statusMessage("Dealer and Tenant Id mismatch")
          .build());
    } catch (Exception e) {
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ResponseDto.builder()
          .statusCode(HttpStatus.INTERNAL_SERVER_ERROR.value())
          .statusMessage("Failed to fetch dealer: " + e.getMessage())
          .build());
    }
  }

  /**
   * Returns a list of dealers with the given page and sort options.
   *
   * @param pageable The page and size options.
   * @param sort The sort options.
   * @return A ResponseEntity containing a list of dealers.
   */
  @GetMapping("/list")
  public ResponseEntity<?> listDealers(@RequestHeader("X-Tenant-Id") String tenantId, Pageable pageable, Sort sort) {
    try {
      return ResponseEntity.status(HttpStatus.OK).body(dealerService.listDealers(tenantId, pageable, sort));
    } catch (IllegalArgumentException e) {
      return ResponseEntity.badRequest().body(ResponseDto.builder()
          .statusCode(HttpStatus.BAD_REQUEST.value())
          .statusMessage("Dealer and Tenant Id mismatch")
          .build());
    } catch (Exception e) {
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ResponseDto.builder()
          .statusCode(HttpStatus.INTERNAL_SERVER_ERROR.value())
          .statusMessage("Failed to fetch dealer: " + e.getMessage())
          .build());
    }
  }

  /**
   * Updates a dealer with the given id.
   *
   * @param id The dealer's id.
   * @param dealerUpdateDto The dealer's updated data.
   * @return A ResponseEntity with a status code of 200 and a message if the dealer is updated successfully, or a ResponseEntity with a status code of 400 if the subscription type is invalid, or a ResponseEntity with a status code of 404 if the dealer is not found.
   */
  @PatchMapping("/{id}")
  public ResponseEntity<?> updateDealer(
      @RequestHeader("X-Tenant-Id") String tenantId,
      @PathVariable UUID id,
      @RequestBody DealerUpdateDto dealerUpdateDto) {
    try {
      DealersDto dealersDto = DealersDto.builder()
          .id(id)
          .tenantId(tenantId)
          .name(dealerUpdateDto.getName())
          .email(dealerUpdateDto.getEmail())
          .subscriptionType(dealerUpdateDto.getSubscriptionType() != null ? 
              SubscriptionType.valueOf(dealerUpdateDto.getSubscriptionType()) : null)
          .build();

      Boolean isUpdated = dealerService.updateDealerDetails(dealersDto);

      if (isUpdated) {
        return ResponseEntity.ok(ResponseDto.builder()
            .statusCode(HttpStatus.OK.value())
            .statusMessage("Dealer updated successfully")
            .build());
      }
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Failed to update dealer");
    } catch (IllegalArgumentException e) {
      return ResponseEntity.badRequest().body(ResponseDto.builder()
          .statusCode(HttpStatus.BAD_REQUEST.value())
          .statusMessage(e.getMessage())
          .build());
    } catch (EntityNotFoundException ex) {
      return ResponseEntity.notFound().build();
    }
  }

  /**
   * Delete a dealer by id.
   *
   * @param id The dealer's id.
   * @return A ResponseEntity with a status code of 200 and a message if the dealer is deleted successfully, or a ResponseEntity with a status code of 404 if the dealer is not found.
   */
  @DeleteMapping("/{id}")
  public ResponseEntity<?> deleteDealer(
      @RequestHeader("X-Tenant-Id") String tenantId,
      @PathVariable UUID id) {
    try {
      Boolean isDeleted = dealerService.deleteDealer(id, tenantId);
      if (isDeleted) {
        return ResponseEntity.ok(ResponseDto.<Void>builder()
            .statusCode(200)
            .statusMessage("Dealer deleted successfully")
            .build());
      }
      return ResponseEntity.status(500).body(ResponseDto.<Void>builder()
          .statusCode(500)
          .statusMessage("Failed to delete dealer")
          .build());
    } catch (EntityNotFoundException ex) {
      return ResponseEntity.notFound().build();
    } catch (IllegalArgumentException e) {
      return ResponseEntity.badRequest().body(ResponseDto.builder()
          .statusCode(HttpStatus.BAD_REQUEST.value())
          .statusMessage(e.getMessage())
          .build());
    }
  }
}
