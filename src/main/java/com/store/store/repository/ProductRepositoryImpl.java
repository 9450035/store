package com.store.store.repository;

import com.store.store.model.Product;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Repository
public class ProductRepositoryImpl implements ProductRepositoryCustom {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Page<Product> searchAndFilterProducts(String query, Long categoryId, Map<String, String> propertyFilters, Pageable pageable) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Product> cq = cb.createQuery(Product.class);
        Root<Product> product = cq.from(Product.class);

        List<Predicate> predicates = new ArrayList<>();

        // Active products only
        predicates.add(cb.equal(product.get("active"), true));

        // Category filter
        if (categoryId != null) {
            predicates.add(cb.equal(product.get("category").get("id"), categoryId));
        }

        // Text search
        if (query != null && !query.trim().isEmpty()) {
            String searchPattern = "%" + query.trim().toLowerCase() + "%";
            Predicate namePredicate = cb.like(cb.lower(product.get("name")), searchPattern);
            Predicate descPredicate = cb.like(cb.lower(product.get("description")), searchPattern);
            predicates.add(cb.or(namePredicate, descPredicate));
        }

        // Property filters using EXISTS subqueries
        if (propertyFilters != null && !propertyFilters.isEmpty()) {
            for (Map.Entry<String, String> filter : propertyFilters.entrySet()) {
                String propertyName = filter.getKey();
                String propertyValue = filter.getValue();

                if (propertyName != null && propertyValue != null && !propertyValue.trim().isEmpty()) {
                    Subquery<Long> propertySubquery = cq.subquery(Long.class);
                    Root<Product> subProduct = propertySubquery.from(Product.class);
                    Join<Object, Object> properties = subProduct.join("properties");

                    List<Predicate> subPredicates = new ArrayList<>();
                    subPredicates.add(cb.equal(subProduct.get("id"), product.get("id")));
                    subPredicates.add(cb.equal(properties.get("searchable"), true));
                    subPredicates.add(cb.equal(properties.get("name"), propertyName));
                    subPredicates.add(cb.like(cb.lower(properties.get("value")), 
                            "%" + propertyValue.trim().toLowerCase() + "%"));

                    propertySubquery.select(cb.literal(1L))
                            .where(cb.and(subPredicates.toArray(new Predicate[0])));

                    predicates.add(cb.exists(propertySubquery));
                }
            }
        }

        cq.where(cb.and(predicates.toArray(new Predicate[0])));
        cq.select(product).distinct(true);

        // Apply sorting
        if (pageable.getSort().isSorted()) {
            List<Order> orders = new ArrayList<>();
            pageable.getSort().forEach(sort -> {
                Order order = sort.isAscending() 
                    ? cb.asc(product.get(sort.getProperty()))
                    : cb.desc(product.get(sort.getProperty()));
                orders.add(order);
            });
            cq.orderBy(orders);
        }

        // Execute query for total count
        CriteriaQuery<Long> countQuery = cb.createQuery(Long.class);
        Root<Product> countRoot = countQuery.from(Product.class);
        countQuery.select(cb.countDistinct(countRoot))
                .where(cb.and(predicates.toArray(new Predicate[0])));
        Long totalCount = entityManager.createQuery(countQuery).getSingleResult();

        // Execute paginated query
        TypedQuery<Product> typedQuery = entityManager.createQuery(cq);
        typedQuery.setFirstResult((int) pageable.getOffset());
        typedQuery.setMaxResults(pageable.getPageSize());

        List<Product> results = typedQuery.getResultList();

        return new PageImpl<>(results, pageable, totalCount);
    }
}



