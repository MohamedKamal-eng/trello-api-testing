package com.trello.api.models.label;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Minimal Trello Label model.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class LabelModel {

    private String id;
    private String name;

    @JsonProperty("idBoard")
    private String idBoard;

    private String color;

    public String getId() {
        return id;
    }

    public LabelModel setId(String id) {
        this.id = id;
        return this;
    }

    public String getName() {
        return name;
    }

    public LabelModel setName(String name) {
        this.name = name;
        return this;
    }

    public String getIdBoard() {
        return idBoard;
    }

    public LabelModel setIdBoard(String idBoard) {
        this.idBoard = idBoard;
        return this;
    }

    public String getColor() {
        return color;
    }

    public LabelModel setColor(String color) {
        this.color = color;
        return this;
    }
}