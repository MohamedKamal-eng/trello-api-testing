package com.trello.api.models.checklist;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Minimal Trello Checklist model used in tests.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class ChecklistModel {

    private String id;
    private String name;

    @JsonProperty("idCard")
    private String idCard;

    public String getId() {
        return id;
    }

    public ChecklistModel setId(String id) {
        this.id = id;
        return this;
    }

    public String getName() {
        return name;
    }

    public ChecklistModel setName(String name) {
        this.name = name;
        return this;
    }

    public String getIdCard() {
        return idCard;
    }

    public ChecklistModel setIdCard(String idCard) {
        this.idCard = idCard;
        return this;
    }
}