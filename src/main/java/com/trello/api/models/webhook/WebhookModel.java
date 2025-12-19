package com.trello.api.models.webhook;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Minimal Trello Webhook model used in tests.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class WebhookModel {

    private String id;

    @JsonProperty("callbackURL")
    private String callbackURL;

    @JsonProperty("idModel")
    private String idModel;

    private Boolean active;

    public String getId() {
        return id;
    }

    public WebhookModel setId(String id) {
        this.id = id;
        return this;
    }

    public String getCallbackURL() {
        return callbackURL;
    }

    public WebhookModel setCallbackURL(String callbackURL) {
        this.callbackURL = callbackURL;
        return this;
    }

    public String getIdModel() {
        return idModel;
    }

    public WebhookModel setIdModel(String idModel) {
        this.idModel = idModel;
        return this;
    }

    public Boolean getActive() {
        return active;
    }

    public WebhookModel setActive(Boolean active) {
        this.active = active;
        return this;
    }
}