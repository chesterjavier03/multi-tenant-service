package com.dealersautocenter.inventoryservice.controller;

import com.dealersautocenter.inventoryservice.dto.ResponseDto;
import com.dealersautocenter.inventoryservice.dto.VehiclesDto;
import com.dealersautocenter.inventoryservice.enums.SubscriptionType;
import com.dealersautocenter.inventoryservice.service.IDealersService;
import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/api/admin", produces = MediaType.APPLICATION_JSON_VALUE)
@PreAuthorize("hasRole('GLOBAL_ADMIN')")
@RequiredArgsConstructor
@Slf4j
public class AdminController {

  private final IDealersService dealersService;

  @GetMapping("/countBySubscription")
  public ResponseEntity<ResponseDto<Map<SubscriptionType, Long>>> countBySubscriptionType(
      @RequestHeader("X-Tenant-Id") String tenantId
  ) {
    try {
      Map<SubscriptionType, Long> counts = dealersService.countBySubscriptionType(tenantId);

      return ResponseEntity.ok(ResponseDto.<Map<SubscriptionType, Long>>builder()
          .statusCode(200)
          .data(counts)
          .statusMessage("Dealer counts retrieved successfully")
          .build());
    } catch (IllegalArgumentException e) {
      return ResponseEntity.status(HttpStatus.BAD_REQUEST)
          .body(ResponseDto.<Map<SubscriptionType, Long>>builder()
          .statusCode(HttpStatus.BAD_REQUEST.value())
          .statusMessage(e.getMessage())
          .build());
    } catch (Exception e) {
      return ResponseEntity.status(500).body(ResponseDto.<Map<SubscriptionType, Long>>builder()
          .statusCode(500)
          .statusMessage("Error retrieving dealer counts: " + e.getMessage())
          .build());
    }
  }

}
