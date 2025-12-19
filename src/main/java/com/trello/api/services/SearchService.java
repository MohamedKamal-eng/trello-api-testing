package com.trello.api.services;

import com.trello.api.core.BaseService;
import com.trello.api.core.RequestFactory;
import io.restassured.response.Response;

/**
 * Service for Trello Search endpoints.
 *
 * Excel: GET /1/search → here: /search (baseUrl already has /1).
 */
public class SearchService extends BaseService {

    private static final String SEARCH_ENDPOINT = "/search";

    public SearchService(RequestFactory requestFactory) {
        super(requestFactory);
    }

    // ---------- AUTHENTICATED SEARCH ----------

    /**
     * Generic authenticated search wrapper.
     */
    public Response searchAuthenticated(
            String query,
            String modelTypes,
            Integer limit,
            Integer page,
            String idBoards,
            String labels
    ) {
        var spec = requestFactory.authenticated();

        if (query != null && !query.isBlank()) {
            spec = spec.queryParam("query", query);
        }
        if (modelTypes != null && !modelTypes.isBlank()) {
            spec = spec.queryParam("modelTypes", modelTypes);
        }
        if (limit != null) {
            spec = spec.queryParam("limit", limit);
        }
        if (page != null) {
            spec = spec.queryParam("page", page);
        }
        if (idBoards != null && !idBoards.isBlank()) {
            spec = spec.queryParam("idBoards", idBoards);
        }
        if (labels != null && !labels.isBlank()) {
            spec = spec.queryParam("labels", labels);
        }

        return spec.when()
                .get(SEARCH_ENDPOINT);
    }

    // ---------- UNAUTHENTICATED SEARCH ----------

    /**
     * Same as searchAuthenticated but uses unauthenticated request.
     * Used for SEARCH_005 negative case.
     */
    public Response searchUnauthenticated(
            String query,
            String modelTypes,
            Integer limit,
            Integer page,
            String idBoards,
            String labels
    ) {
        var spec = requestFactory.unauthenticated();

        if (query != null && !query.isBlank()) {
            spec = spec.queryParam("query", query);
        }
        if (modelTypes != null && !modelTypes.isBlank()) {
            spec = spec.queryParam("modelTypes", modelTypes);
        }
        if (limit != null) {
            spec = spec.queryParam("limit", limit);
        }
        if (page != null) {
            spec = spec.queryParam("page", page);
        }
        if (idBoards != null && !idBoards.isBlank()) {
            spec = spec.queryParam("idBoards", idBoards);
        }
        if (labels != null && !labels.isBlank()) {
            spec = spec.queryParam("labels", labels);
        }

        return spec.when()
                .get(SEARCH_ENDPOINT);
    }
}