package com.trello.api.core;

import com.trello.api.config.ApiConfig;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

/**
 * Central place to build authenticated and unauthenticated RestAssured requests.
 * Tests must NOT use this directly; only services should.
 */
public class RequestFactory {

    private final RequestSpecification authenticatedSpec;
    private final RequestSpecification unauthenticatedSpec;

    public RequestFactory() {

        AllureRestAssured allureFilter = new AllureRestAssured();

        authenticatedSpec = new RequestSpecBuilder()
                .setBaseUri(ApiConfig.getBaseUrl())
                .setContentType(ContentType.JSON)
                .addQueryParam("key", ApiConfig.getApiKey())
                .addQueryParam("token", ApiConfig.getApiToken())
                .addFilter(allureFilter)
                .build();

        unauthenticatedSpec = new RequestSpecBuilder()
                .setBaseUri(ApiConfig.getBaseUrl())
                .setContentType(ContentType.JSON)
                .addFilter(allureFilter)
                .build();
    }

    /**
     * Authenticated request, includes key + token.
     */
    public RequestSpecification authenticated() {
        return RestAssured.given().spec(authenticatedSpec);
    }

    /**
     * Unauthenticated request, used for negative "no auth" tests.
     */
    public RequestSpecification unauthenticated() {
        return RestAssured.given().spec(unauthenticatedSpec);
    }
}