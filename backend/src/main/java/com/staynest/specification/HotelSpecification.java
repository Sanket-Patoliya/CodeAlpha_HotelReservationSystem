package com.staynest.specification;

import com.staynest.entity.Hotel;
import com.staynest.entity.Room;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class HotelSpecification {

    public static Specification<Hotel> filterHotels(String search, String city, BigDecimal minPrice, BigDecimal maxPrice, Double minRating) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (StringUtils.hasText(search)) {
                String searchPattern = "%" + search.toLowerCase() + "%";
                Predicate namePredicate = criteriaBuilder.like(criteriaBuilder.lower(root.get("name")), searchPattern);
                Predicate cityPredicate = criteriaBuilder.like(criteriaBuilder.lower(root.get("city")), searchPattern);
                Predicate addressPredicate = criteriaBuilder.like(criteriaBuilder.lower(root.get("address")), searchPattern);
                predicates.add(criteriaBuilder.or(namePredicate, cityPredicate, addressPredicate));
            }

            if (StringUtils.hasText(city)) {
                predicates.add(criteriaBuilder.equal(criteriaBuilder.lower(root.get("city")), city.toLowerCase()));
            }

            if (minRating != null) {
                predicates.add(criteriaBuilder.ge(root.get("rating"), minRating));
            }

            if (minPrice != null || maxPrice != null) {
                Join<Hotel, Room> roomJoin = root.join("rooms");
                if (minPrice != null) {
                    predicates.add(criteriaBuilder.ge(roomJoin.get("price"), minPrice));
                }
                if (maxPrice != null) {
                    predicates.add(criteriaBuilder.le(roomJoin.get("price"), maxPrice));
                }
                query.distinct(true);
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}
