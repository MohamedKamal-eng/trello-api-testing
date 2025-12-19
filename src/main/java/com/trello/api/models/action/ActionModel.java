package com.trello.api.models.action;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Minimal Trello Action model used by ACTION and COMMENT tests.
 *
 * Trello actions are used for many things (comments, moves, etc.).
 * This model focuses on the fields we actually assert in tests.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class ActionModel {

    private String id;
    private String type;
    private String date;

    @JsonProperty("idMemberCreator")
    private String idMemberCreator;

    @JsonProperty("data")
    private ActionData data;

    public String getId() {
        return id;
    }

    public ActionModel setId(String id) {
        this.id = id;
        return this;
    }

    public String getType() {
        return type;
    }

    public ActionModel setType(String type) {
        this.type = type;
        return this;
    }

    public String getDate() {
        return date;
    }

    public ActionModel setDate(String date) {
        this.date = date;
        return this;
    }

    public String getIdMemberCreator() {
        return idMemberCreator;
    }

    public ActionModel setIdMemberCreator(String idMemberCreator) {
        this.idMemberCreator = idMemberCreator;
        return this;
    }

    public ActionData getData() {
        return data;
    }

    public ActionModel setData(ActionData data) {
        this.data = data;
        return this;
    }

    // ---------------------------------------------------------
    // Nested data object
    // ---------------------------------------------------------
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ActionData {

        private String text; // used for commentCard actions

        @JsonProperty("card")
        private ActionCard card;

        public String getText() {
            return text;
        }

        public ActionData setText(String text) {
            this.text = text;
            return this;
        }

        public ActionCard getCard() {
            return card;
        }

        public ActionData setCard(ActionCard card) {
            this.card = card;
            return this;
        }
    }

    // ---------------------------------------------------------
    // Nested card object inside data
    // ---------------------------------------------------------
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ActionCard {

        private String id;
        private String name;

        public String getId() {
            return id;
        }

        public ActionCard setId(String id) {
            this.id = id;
            return this;
        }

        public String getName() {
            return name;
        }

        public ActionCard setName(String name) {
            this.name = name;
            return this;
        }
    }
}