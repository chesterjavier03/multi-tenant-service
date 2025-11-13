package com.dealersautocenter.inventoryservice.entity;

import com.dealersautocenter.inventoryservice.enums.VehicleStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import java.math.BigDecimal;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * @author chesterjavier
 * @Date 11/10/25
 */
@Entity
@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Vehicle extends BaseEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;

  @Column(name = "tenant_id", nullable = false)
  private String tenantId;

  @ManyToOne
  @JoinColumn(name = "dealer_id", nullable = false)
  private Dealer dealer;
  
  @Column(nullable = false)
  private String model;
  
  @Column(nullable = false, precision = 18, scale = 2)
  private BigDecimal price;
  
  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private VehicleStatus status;

}
