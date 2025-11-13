package com.dealersautocenter.inventoryservice.repository.impl;

import com.dealersautocenter.inventoryservice.entity.Dealer;
import com.dealersautocenter.inventoryservice.entity.Vehicle;
import com.dealersautocenter.inventoryservice.enums.SubscriptionType;
import com.dealersautocenter.inventoryservice.enums.VehicleStatus;
import com.dealersautocenter.inventoryservice.repository.VehiclesRepositoryCustom;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Order;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

/**
 * @author chesterjavier
 * @Date 11/10/25
 */
@Repository
public class VehiclesRepositoryImpl implements VehiclesRepositoryCustom {

  @PersistenceContext
  private EntityManager em;

  @Override
  public Page<Vehicle> findByTenantAndFilters(
      String model,
      VehicleStatus status,
      BigDecimal priceMin,
      BigDecimal priceMax,
      Pageable pageable) {

    CriteriaBuilder cb = em.getCriteriaBuilder();
    CriteriaQuery<Vehicle> cq = cb.createQuery(Vehicle.class);
    Root<Vehicle> vehicle = cq.from(Vehicle.class);

    List<Predicate> predicates = new ArrayList<>();

    if (model != null) {
      predicates.add(cb.equal(vehicle.get("model"), model));
    }
    if (status != null) {
      predicates.add(cb.equal(vehicle.get("status"), status));
    }
    if (priceMin != null) {
      predicates.add(cb.greaterThanOrEqualTo(vehicle.get("price"), priceMin));
    }
    if (priceMax != null) {
      predicates.add(cb.lessThanOrEqualTo(vehicle.get("price"), priceMax));
    }

    cq.where(predicates.toArray(new Predicate[0]));

    // Add sort orders from pageable
    if (pageable.getSort() != null) {
      List<Order> orders = new ArrayList<>();
      for (Sort.Order order : pageable.getSort()) {
        Path<?> path = vehicle.get(order.getProperty());
        orders.add(order.isAscending() ? cb.asc(path) : cb.desc(path));
      }
      cq.orderBy(orders);
    }

    TypedQuery<Vehicle> query = em.createQuery(cq);

    // Pagination
    int totalRows = query.getResultList().size();
    query.setFirstResult((int) pageable.getOffset());
    query.setMaxResults(pageable.getPageSize());

    List<Vehicle> resultList = query.getResultList();

    return new PageImpl<>(resultList, pageable, totalRows);
  }


  @Override
  public Page<Vehicle> findPremiumByTenantAndFilters(
      String model,
      VehicleStatus status,
      BigDecimal priceMin,
      BigDecimal priceMax,
      Pageable pageable) {

    CriteriaBuilder cb = em.getCriteriaBuilder();
    CriteriaQuery<Vehicle> cq = cb.createQuery(Vehicle.class);
    Root<Vehicle> vehicle = cq.from(Vehicle.class);
    Join<Vehicle, Dealer> dealer = vehicle.join("dealer");

    List<Predicate> predicates = new ArrayList<>();

    predicates.add(cb.equal(dealer.get("subscriptionType"), Dealer.builder().subscriptionType(
        SubscriptionType.PREMIUM).build()));

    if (model != null) {
      predicates.add(cb.equal(vehicle.get("model"), model));
    }
    if (status != null) {
      predicates.add(cb.equal(vehicle.get("status"), status));
    }
    if (priceMin != null) {
      predicates.add(cb.greaterThanOrEqualTo(vehicle.get("price"), priceMin));
    }
    if (priceMax != null) {
      predicates.add(cb.lessThanOrEqualTo(vehicle.get("price"), priceMax));
    }

    cq.where(predicates.toArray(new Predicate[0]));

    if (pageable.getSort() != null) {
      List<Order> orders = new ArrayList<>();
      for (Sort.Order order : pageable.getSort()) {
        Path<?> path;
        if (order.getProperty().startsWith("dealer.")) {
          path = dealer.get(order.getProperty().substring(7));
        } else {
          path = vehicle.get(order.getProperty());
        }
        orders.add(order.isAscending() ? cb.asc(path) : cb.desc(path));
      }
      cq.orderBy(orders);
    }

    TypedQuery<Vehicle> query = em.createQuery(cq);

    int totalRows = query.getResultList().size();
    query.setFirstResult((int) pageable.getOffset());
    query.setMaxResults(pageable.getPageSize());

    List<Vehicle> resultList = query.getResultList();

    return new PageImpl<>(resultList, pageable, totalRows);
  }

  @Override
  public Page<Vehicle> findPremiumByTenant(SubscriptionType subscriptionType, String tenantId,
      Pageable pageable) {
    CriteriaBuilder cb = em.getCriteriaBuilder();
    CriteriaQuery<Vehicle> cq = cb.createQuery(Vehicle.class);
    Root<Vehicle> vehicle = cq.from(Vehicle.class);
    Join<Vehicle, Dealer> dealer = vehicle.join("dealer");

    List<Predicate> predicates = new ArrayList<>();

    predicates.add(cb.equal(dealer.get("subscriptionType"), subscriptionType));

    if (tenantId != null) {
      predicates.add(cb.equal(vehicle.get("tenantId"), tenantId));
    }

    cq.where(predicates.toArray(new Predicate[0]));

    if (pageable.getSort() != null) {
      List<Order> orders = new ArrayList<>();
      for (Sort.Order order : pageable.getSort()) {
        Path<?> path;
        if (order.getProperty().startsWith("dealer.")) {
          path = dealer.get(order.getProperty().substring(7));
        } else {
          path = vehicle.get(order.getProperty());
        }
        orders.add(order.isAscending() ? cb.asc(path) : cb.desc(path));
      }
      cq.orderBy(orders);
    }

    TypedQuery<Vehicle> query = em.createQuery(cq);

    int totalRows = query.getResultList().size();
    query.setFirstResult((int) pageable.getOffset());
    query.setMaxResults(pageable.getPageSize());

    List<Vehicle> resultList = query.getResultList();

    return new PageImpl<>(resultList, pageable, totalRows);
  }
}
