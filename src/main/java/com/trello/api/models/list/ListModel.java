package com.trello.api.models.list;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Minimal Trello List model (used in BOARD_011 and later in LIST module).
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class ListModel {

    private String id;
    private String name;

    @JsonProperty("idBoard")
    private String idBoard;

    @JsonProperty("closed")
    private Boolean closed;

    public String getId() {
        return id;
    }

    public ListModel setId(String id) {
        this.id = id;
        return this;
    }

    public String getName() {
        return name;
    }

    public ListModel setName(String name) {
        this.name = name;
        return this;
    }

    public String getIdBoard() {
        return idBoard;
    }

    public ListModel setIdBoard(String idBoard) {
        this.idBoard = idBoard;
        return this;
    }

    public Boolean getClosed() {
        return closed;
    }

    public ListModel setClosed(Boolean closed) {
        this.closed = closed;
        return this;
    }
}