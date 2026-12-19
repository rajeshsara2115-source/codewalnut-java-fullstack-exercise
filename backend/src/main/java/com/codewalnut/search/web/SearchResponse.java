package com.codewalnut.search.web;

import com.codewalnut.search.model.Product;

import java.util.List;

/**
 * Response shape for GET /api/products/search:
 * { items: [{id, name, category, priceCents}], page, size, total, totalPages }
 */
public record SearchResponse(List<Item> items, int page, int size, long total, long totalPages) {

    public record Item(String id, String name, String category, long priceCents) {

        public static Item from(Product product) {
            return new Item(
                    product.getId(),
                    product.getName(),
                    product.getCategory(),
                    product.getPriceCents());
        }
    }
}
