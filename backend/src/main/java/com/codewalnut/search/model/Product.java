package com.codewalnut.search.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.Locale;

/**
 * A product that can be searched.
 *
 * <p>{@code nameKey} is the lowercase form of {@code name}. Searching and
 * sorting use {@code nameKey} so matching is case-insensitive and the order
 * is stable, while the original {@code name} is what we show to the user.
 */
@Entity
@Table(name = "product")
public class Product {

    @Id
    private String id;

    @Column(nullable = false)
    private String name;

    @Column(name = "name_key", nullable = false)
    private String nameKey;

    @Column(nullable = false)
    private String category;

    @Column(name = "price_cents", nullable = false)
    private long priceCents;

    @Column(nullable = false)
    private boolean active;

    protected Product() {
        // Required by JPA.
    }

    public Product(String id, String name, String category, long priceCents, boolean active) {
        this.id = id;
        this.name = name;
        this.nameKey = name.toLowerCase(Locale.ROOT);
        this.category = category;
        this.priceCents = priceCents;
        this.active = active;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getNameKey() {
        return nameKey;
    }

    public String getCategory() {
        return category;
    }

    public long getPriceCents() {
        return priceCents;
    }

    public boolean isActive() {
        return active;
    }
}
