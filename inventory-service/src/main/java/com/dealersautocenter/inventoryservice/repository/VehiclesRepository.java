package com.dealersautocenter.inventoryservice.repository;

import com.dealersautocenter.inventoryservice.entity.Vehicle;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * @author chesterjavier
 * @Date 11/10/25
 */
public interface VehiclesRepository extends JpaRepository<Vehicle, UUID>, VehiclesRepositoryCustom {

}
