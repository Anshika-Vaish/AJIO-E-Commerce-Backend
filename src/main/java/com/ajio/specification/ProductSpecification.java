package com.ajio.specification;

import com.ajio.entity.Product;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;

public class ProductSpecification {

    public static Specification<Product> hasKeyword(String keyword) {

        if (keyword == null || keyword.isBlank()) {
            return Specification.unrestricted();
        }

        return (root, query, cb) ->

                cb.like(
                        cb.lower(root.get("name")),
                        "%" + keyword.toLowerCase() + "%"
                );
    }

    public static Specification<Product> hasCategory(String category) {

        if (category == null || category.isBlank()) {
            return Specification.unrestricted();
        }
        return (root, query, cb) ->

                cb.equal(
                        cb.lower(root.get("category")),
                        category.toLowerCase()
                );
    }

    public static Specification<Product> minPrice(BigDecimal minPrice) {

        if (minPrice == null) {
            return Specification.unrestricted();
        }
        return (root, query, cb) ->

              cb.greaterThanOrEqualTo(
                        root.get("price"),
                        minPrice
                );
    }

    public static Specification<Product> maxPrice(BigDecimal maxPrice) {

        if (maxPrice == null) {
            return Specification.unrestricted();
        }

        return (root, query, cb) ->

             cb.lessThanOrEqualTo(
                        root.get("price"),
                        maxPrice
                );
    }


}
