package com.trello.api.models.organization;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Minimal Trello Organization (Workspace) model.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class OrganizationModel {

    private String id;

    private String name;

    @JsonProperty("displayName")
    private String displayName;

    public String getId() {
        return id;
    }

    public OrganizationModel setId(String id) {
        this.id = id;
        return this;
    }

    public String getName() {
        return name;
    }

    public OrganizationModel setName(String name) {
        this.name = name;
        return this;
    }

    public String getDisplayName() {
        return displayName;
    }

    public OrganizationModel setDisplayName(String displayName) {
        this.displayName = displayName;
        return this;
    }
}