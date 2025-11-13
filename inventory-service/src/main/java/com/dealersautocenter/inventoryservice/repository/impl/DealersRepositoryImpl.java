package com.dealersautocenter.inventoryservice.repository.impl;

import com.dealersautocenter.inventoryservice.entity.Dealer;
import com.dealersautocenter.inventoryservice.repository.DealersRepositoryCustom;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

/**
 * @author chesterjavier
 * @Date 11/11/25
 */
@Repository
public class DealersRepositoryImpl implements DealersRepositoryCustom {

  @PersistenceContext
  private EntityManager em;

  @Override
  public Optional<Dealer> findByEmail(String email) {
    CriteriaBuilder cb = em.getCriteriaBuilder();
    CriteriaQuery<Dealer> cq = cb.createQuery(Dealer.class);
    Root<Dealer> dealer = cq.from(Dealer.class);
    
    cq.where(cb.equal(cb.lower(dealer.get("email")), email.toLowerCase()));
    
    try {
        Dealer result = em.createQuery(cq).getSingleResult();
        return Optional.ofNullable(result);
    } catch (Exception e) {
        return Optional.empty();
    }
  }

  @Override
  public List<Object[]> countDealersBySubscriptionType() {
    CriteriaBuilder cb = em.getCriteriaBuilder();
    CriteriaQuery<Object[]> query = cb.createQuery(Object[].class);
    Root<Dealer> dealer = query.from(Dealer.class);

    query.multiselect(
        dealer.get("subscriptionType"),
        cb.count(dealer)
    );

    query.groupBy(dealer.get("subscriptionType"));

    return em.createQuery(query).getResultList();
  }

  @Override
  public List<Object[]> countDealersBySubscriptionTypeAndTenantId(Long tenantId) {
    CriteriaBuilder cb = em.getCriteriaBuilder();
    CriteriaQuery<Object[]> query = cb.createQuery(Object[].class);
    Root<Dealer> dealer = query.from(Dealer.class);

    query.multiselect(
        dealer.get("subscriptionType"),
        cb.count(dealer)
    );

    query.where(cb.equal(dealer.get("tenantId"), tenantId));

    query.groupBy(dealer.get("subscriptionType"));

    return em.createQuery(query).getResultList();
  }
}
