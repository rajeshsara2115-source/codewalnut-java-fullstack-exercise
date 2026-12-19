package com.codewalnut.search.service;

import com.codewalnut.search.model.Product;
import com.codewalnut.search.repository.ProductRepository;
import com.codewalnut.search.web.SearchResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.Locale;
import java.util.Set;

/**
 * Validates the search parameters and runs the search.
 *
 * <p>All validation lives here, in one place. Bad input throws
 * {@link IllegalArgumentException}, which the controller turns into a
 * 400 response - bad input must never become a 500.
 */
@Service
public class SearchService {

    static final int MAX_QUERY_LENGTH = 80;
    static final int MAX_PAGE = 1000;
    static final int MAX_SIZE = 100;
    static final Set<String> CATEGORIES = Set.of("TOOLS", "OFFICE", "ELECTRONICS");

    private final ProductRepository repository;

    public SearchService(ProductRepository repository) {
        this.repository = repository;
    }

    public SearchResponse search(String q, String category, String page, String size) {
        String prefix = normalizeQuery(q);
        String validCategory = validateCategory(category);
        int validPage = parseInt(page, "page", 0, MAX_PAGE);
        int validSize = parseInt(size, "size", 1, MAX_SIZE);

        Page<Product> result = repository.search(
                escapeLike(prefix), validCategory, PageRequest.of(validPage, validSize));

        long total = result.getTotalElements();
        // ceil(total / size); 0 when there are no results at all.
        long totalPages = total == 0 ? 0 : (total + validSize - 1) / validSize;

        return new SearchResponse(
                result.getContent().stream().map(SearchResponse.Item::from).toList(),
                validPage,
                validSize,
                total,
                totalPages);
    }

    /** Trim and lowercase the query; blank means "match everything". */
    private String normalizeQuery(String q) {
        String normalized = q == null ? "" : q.trim().toLowerCase(Locale.ROOT);
        if (normalized.length() > MAX_QUERY_LENGTH) {
            throw new IllegalArgumentException(
                    "q must be at most " + MAX_QUERY_LENGTH + " characters");
        }
        return normalized;
    }

    /** Empty means all categories; anything else must match exactly. */
    private String validateCategory(String category) {
        String value = category == null ? "" : category;
        if (!value.isEmpty() && !CATEGORIES.contains(value)) {
            throw new IllegalArgumentException(
                    "category must be one of TOOLS, OFFICE, ELECTRONICS");
        }
        return value;
    }

    private int parseInt(String raw, String name, int min, int max) {
        final int value;
        try {
            value = Integer.parseInt(raw == null ? "" : raw.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(name + " must be a whole number");
        }
        if (value < min || value > max) {
            throw new IllegalArgumentException(
                    name + " must be between " + min + " and " + max);
        }
        return value;
    }

    /**
     * Escapes the SQL LIKE wildcards so user input is matched literally:
     * "%" and "_" lose their special meaning, and "\" escapes itself.
     * Characters like "+" or "." have no special meaning in LIKE at all,
     * so "A+B" and ".*" are already literal - no regex is ever built
     * from user input.
     */
    static String escapeLike(String value) {
        StringBuilder escaped = new StringBuilder(value.length());
        for (char c : value.toCharArray()) {
            if (c == '%' || c == '_' || c == '\\') {
                escaped.append('\\');
            }
            escaped.append(c);
        }
        return escaped.toString();
    }
}
