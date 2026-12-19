package com.codewalnut.search.web;

import com.codewalnut.search.service.SearchService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/products")
public class ProductSearchController {

    private final SearchService searchService;

    public ProductSearchController(SearchService searchService) {
        this.searchService = searchService;
    }

    /**
     * Parameters arrive as Strings on purpose: if they were typed as int,
     * a non-numeric value like page=abc would fail before our code runs.
     * Reading them as text lets the service validate everything the same
     * way and always answer bad input with a clean 400.
     */
    @GetMapping("/search")
    public ResponseEntity<?> search(
            @RequestParam(defaultValue = "") String q,
            @RequestParam(defaultValue = "") String category,
            @RequestParam(defaultValue = "0") String page,
            @RequestParam(defaultValue = "20") String size) {
        try {
            return ResponseEntity.ok(searchService.search(q, category, page, size));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
