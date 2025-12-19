package com.trello.api.services;

import com.trello.api.config.ApiConfig;
import com.trello.api.core.BaseService;
import com.trello.api.core.RequestFactory;
import com.trello.api.models.webhook.WebhookModel;
import io.restassured.response.Response;

/**
 * Service for Trello Webhook endpoints.
 */
public class WebhookService extends BaseService {

    private static final String WEBHOOKS_ENDPOINT = "/webhooks";

    public WebhookService(RequestFactory requestFactory) {
        super(requestFactory);
    }

    // ---------- CREATE ----------

    /**
     * Create webhook with callbackURL + idModel (+ active flag).
     * POST /webhooks?callbackURL=&idModel=&active=
     */
    public Response createWebhook(String callbackUrl, String idModel, boolean active) {
        return requestFactory.authenticated()
                .queryParam("callbackURL", callbackUrl)
                .queryParam("idModel", idModel)
                .queryParam("active", active)
                .when()
                .post(WEBHOOKS_ENDPOINT);
    }

    public WebhookModel createWebhookAsModel(String callbackUrl, String idModel, boolean active) {
        Response response = createWebhook(callbackUrl, idModel, active);
        return response.as(WebhookModel.class);
    }

    /**
     * Create webhook without authentication (WEBHOOK_003).
     */
    public Response createWebhookWithoutAuth(String callbackUrl, String idModel, boolean active) {
        return requestFactory.unauthenticated()
                .queryParam("callbackURL", callbackUrl)
                .queryParam("idModel", idModel)
                .queryParam("active", active)
                .when()
                .post(WEBHOOKS_ENDPOINT);
    }

    /**
     * Create webhook without idModel (WEBHOOK_009).
     */
    public Response createWebhookWithoutIdModel(String callbackUrl, boolean active) {
        return requestFactory.authenticated()
                .queryParam("callbackURL", callbackUrl)
                .queryParam("active", active)
                .when()
                .post(WEBHOOKS_ENDPOINT);
    }

    // ---------- GET ----------

    /**
     * GET /webhooks/{id}
     */
    public Response getWebhookById(String webhookId) {
        return requestFactory.authenticated()
                .pathParam("id", webhookId)
                .when()
                .get(WEBHOOKS_ENDPOINT + "/{id}");
    }

    public WebhookModel getWebhookByIdAsModel(String webhookId) {
        Response response = getWebhookById(webhookId);
        return response.as(WebhookModel.class);
    }

    // ---------- UPDATE ----------

    /**
     * Update webhook callback URL.
     * PUT /webhooks/{id}?callbackURL=<newUrl>
     */
    public Response updateWebhookCallbackUrl(String webhookId, String newCallbackUrl) {
        return requestFactory.authenticated()
                .pathParam("id", webhookId)
                .queryParam("callbackURL", newCallbackUrl)
                .when()
                .put(WEBHOOKS_ENDPOINT + "/{id}");
    }

    public WebhookModel updateWebhookCallbackUrlAsModel(String webhookId, String newCallbackUrl) {
        Response response = updateWebhookCallbackUrl(webhookId, newCallbackUrl);
        return response.as(WebhookModel.class);
    }

    // ---------- DELETE ----------

    /**
     * DELETE /webhooks/{id}
     */
    public Response deleteWebhook(String webhookId) {
        return requestFactory.authenticated()
                .pathParam("id", webhookId)
                .when()
                .delete(WEBHOOKS_ENDPOINT + "/{id}");
    }

    public String buildCallbackUrl() {
        return ApiConfig.getWebhookUrl();
    }

    public String updatedCallbackUrl() {
        return ApiConfig.getUpdatedWebhookUrl();
    }
}