package com.suman.backend.service;

import com.suman.backend.entity.User;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;

@Service
public class UserSpecification {

    public static Specification<User> build(String search, boolean enable) {

        return (root, query, cb) -> {

            List<Predicate> predicates = new ArrayList<>();

            if (search != null && !search.isEmpty()) {
                String like = "%" + search.toLowerCase() + "%";
                predicates.add(
                        cb.like(cb.lower(root.get("firstname")), like)
                );
            }

            // Example for enable flag
            if (enable) {
                predicates.add(cb.equal(root.get("enable"), true));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}