package com.codewalnut.search;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration tests against the seeded FIX-001..FIX-007 fixtures
 * (see src/main/resources/data.sql). FIX-004 is inactive and must
 * never appear in any result.
 */
@SpringBootTest
@AutoConfigureMockMvc
class ProductSearchControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void prefixMatchIsCaseInsensitiveAndTrimsWhitespace() throws Exception {
        // q=" ALPHA " + TOOLS -> FIX-001, FIX-002 (same name, id order), FIX-003.
        // FIX-004 "Alpha Hidden" is inactive, so it is excluded.
        mockMvc.perform(get("/api/products/search")
                        .param("q", " ALPHA ")
                        .param("category", "TOOLS"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(3))
                .andExpect(jsonPath("$.items[0].id").value("FIX-001"))
                .andExpect(jsonPath("$.items[1].id").value("FIX-002"))
                .andExpect(jsonPath("$.items[2].id").value("FIX-003"));
    }

    @Test
    void regexCharactersAreMatchedLiterally() throws Exception {
        // "A+B" must find only "A+B Adapter", not "AB Adapter".
        mockMvc.perform(get("/api/products/search").param("q", "A+B"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.items[0].id").value("FIX-005"));

        // ".*" is a literal prefix no product has, so zero results.
        mockMvc.perform(get("/api/products/search").param("q", ".*"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(0))
                .andExpect(jsonPath("$.totalPages").value(0))
                .andExpect(jsonPath("$.items").isEmpty());
    }

    @Test
    void queryAndCategoryCombine() throws Exception {
        mockMvc.perform(get("/api/products/search")
                        .param("q", "alpha")
                        .param("category", "OFFICE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.items[0].id").value("FIX-007"));
    }

    @Test
    void blankQueryReturnsAllActiveProducts() throws Exception {
        // 7 fixtures, 1 inactive -> 6 active. Sorted by lowercase name,
        // then id: A+B Adapter, AB Adapter, Alpha Drill x2, Alpha Driver,
        // Alpha Notebook.
        mockMvc.perform(get("/api/products/search"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(20))
                .andExpect(jsonPath("$.total").value(6))
                .andExpect(jsonPath("$.totalPages").value(1))
                .andExpect(jsonPath("$.items[0].id").value("FIX-005"))
                .andExpect(jsonPath("$.items[5].id").value("FIX-007"));
    }

    @Test
    void paginationKeepsExactTotals() throws Exception {
        // q=alpha, TOOLS, size=2 -> total 3, totalPages 2.
        mockMvc.perform(get("/api/products/search")
                        .param("q", "alpha").param("category", "TOOLS")
                        .param("size", "2").param("page", "0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(3))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.items[0].id").value("FIX-001"))
                .andExpect(jsonPath("$.items[1].id").value("FIX-002"));

        mockMvc.perform(get("/api/products/search")
                        .param("q", "alpha").param("category", "TOOLS")
                        .param("size", "2").param("page", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(3))
                .andExpect(jsonPath("$.items.length()").value(1))
                .andExpect(jsonPath("$.items[0].id").value("FIX-003"));

        // A valid page beyond the results: empty items, same total.
        mockMvc.perform(get("/api/products/search")
                        .param("q", "alpha").param("category", "TOOLS")
                        .param("size", "2").param("page", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(3))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.items").isEmpty());
    }

    @Test
    void invalidCategoryIs400() throws Exception {
        mockMvc.perform(get("/api/products/search").param("category", "TO"))
                .andExpect(status().isBadRequest());

        // Category matching is exact and case-sensitive.
        mockMvc.perform(get("/api/products/search").param("category", "tools"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void invalidPageAndSizeAre400() throws Exception {
        mockMvc.perform(get("/api/products/search").param("page", "-1"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/products/search").param("page", "1001"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/products/search").param("size", "0"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/products/search").param("size", "101"))
                .andExpect(status().isBadRequest());

        // Non-numeric values are also a clean 400, never a 500.
        mockMvc.perform(get("/api/products/search").param("page", "abc"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/products/search").param("size", "1.5"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void tooLongQueryIs400() throws Exception {
        mockMvc.perform(get("/api/products/search").param("q", "a".repeat(81)))
                .andExpect(status().isBadRequest());

        // Exactly 80 characters is allowed (it simply matches nothing).
        mockMvc.perform(get("/api/products/search").param("q", "a".repeat(80)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(0));
    }

    @Test
    void responseItemsHaveExactShape() throws Exception {
        mockMvc.perform(get("/api/products/search").param("q", "alpha notebook"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].id").value("FIX-007"))
                .andExpect(jsonPath("$.items[0].name").value("Alpha Notebook"))
                .andExpect(jsonPath("$.items[0].category").value("OFFICE"))
                .andExpect(jsonPath("$.items[0].priceCents").value(1500));
    }
}
