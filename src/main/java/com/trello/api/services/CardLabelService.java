package com.trello.api.services;

import com.trello.api.core.BaseService;
import com.trello.api.core.RequestFactory;
import io.restassured.response.Response;

/**
 * Service for operations that relate card <-> label links.
 * Used by SEARCH_007 to attach a label to a card.
 */
public class CardLabelService extends BaseService {

    private static final String CARDS_ENDPOINT = "/cards";

    public CardLabelService(RequestFactory requestFactory) {
        super(requestFactory);
    }

    /**
     * Attach an existing label to a card.
     */
    public Response addExistingLabelToCard(String cardId, String labelId) {
        return requestFactory.authenticated()
                .pathParam("id", cardId)
                .queryParam("value", labelId)
                .when()
                .post(CARDS_ENDPOINT + "/{id}/idLabels");
    }
}