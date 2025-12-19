package com.trello.api.models.card;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Minimal Trello Card model (used in BOARD_012 and later in CARD module).
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class CardModel {

    private String id;
    private String name;

    @JsonProperty("idBoard")
    private String idBoard;

    @JsonProperty("idList")
    private String idList;

    public String getId() {
        return id;
    }

    public CardModel setId(String id) {
        this.id = id;
        return this;
    }

    public String getName() {
        return name;
    }

    public CardModel setName(String name) {
        this.name = name;
        return this;
    }

    public String getIdBoard() {
        return idBoard;
    }

    public CardModel setIdBoard(String idBoard) {
        this.idBoard = idBoard;
        return this;
    }

    public String getIdList() {
        return idList;
    }

    public CardModel setIdList(String idList) {
        this.idList = idList;
        return this;
    }
}