package com.codewalnut.search.repository;

import com.codewalnut.search.model.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductRepository extends JpaRepository<Product, String> {

    /**
     * Active products whose lowercase name starts with {@code prefix},
     * optionally restricted to one exact category.
     *
     * <p>The prefix is matched with SQL {@code LIKE '<prefix>%'} and the
     * caller escapes {@code %}, {@code _} and {@code \} in the user input
     * first (see {@code SearchService}), so every character the user types
     * is treated literally - it is never interpreted as a pattern.
     *
     * <p>Filtering, sorting and pagination all happen in the database
     * query; we never fetch everything and filter in Java.
     */
    @Query(
            value = """
                    SELECT p FROM Product p
                    WHERE p.active = TRUE
                      AND (:category = '' OR p.category = :category)
                      AND p.nameKey LIKE CONCAT(:prefix, '%') ESCAPE '\\'
                    ORDER BY p.nameKey ASC, p.id ASC
                    """,
            countQuery = """
                    SELECT COUNT(p) FROM Product p
                    WHERE p.active = TRUE
                      AND (:category = '' OR p.category = :category)
                      AND p.nameKey LIKE CONCAT(:prefix, '%') ESCAPE '\\'
                    """)
    Page<Product> search(@Param("prefix") String prefix,
                         @Param("category") String category,
                         Pageable pageable);
}
