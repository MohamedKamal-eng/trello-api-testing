package com.trello.api.models.board;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;


/**
 * Minimal Trello Board model for tests.
 * Add more fields if you need them later.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class BoardModel {

    private String id;
    private String name;
    private String desc;

    @JsonProperty("closed")
    private Boolean closed;

    @JsonProperty("url")
    private String url;

    @JsonProperty("idOrganization")
    private String idOrganization;

    public String getId() {
        return id;
    }

    public BoardModel setId(String id) {
        this.id = id;
        return this;
    }

    public String getName() {
        return name;
    }

    public BoardModel setName(String name) {
        this.name = name;
        return this;
    }

    public String getDesc() {
        return desc;
    }

    public BoardModel setDesc(String desc) {
        this.desc = desc;
        return this;
    }

    public Boolean getClosed() {
        return closed;
    }

    public BoardModel setClosed(Boolean closed) {
        this.closed = closed;
        return this;
    }

    public String getUrl() {
        return url;
    }

    public BoardModel setUrl(String url) {
        this.url = url;
        return this;
    }

    public String getIdOrganization() {
        return idOrganization;
    }

    public BoardModel setIdOrganization(String idOrganization) {
        this.idOrganization = idOrganization;
        return this;
    }

}