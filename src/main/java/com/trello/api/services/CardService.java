package com.trello.api.services;

import com.trello.api.core.BaseService;
import com.trello.api.core.RequestFactory;
import com.trello.api.models.card.CardModel;
import io.restassured.response.Response;

import static org.testng.Assert.*;


/**
 * Service for Trello Card endpoints.
 * Tests talk ONLY to this layer (not RestAssured directly).
 */
public class CardService extends BaseService {

    // baseUrl already includes /1 → only /cards here
    private static final String CARDS_ENDPOINT = "/cards";

    public CardService(RequestFactory requestFactory) {
        super(requestFactory);
    }

    // ---------- CREATE ----------

    /**
     * Create card with minimal required fields.
     * POST /cards?name=&idList=
     */
    public Response createCard(String name, String listId) {
        return requestFactory.authenticated()
                .queryParam("name", name)
                .queryParam("idList", listId)
                .when()
                .post(CARDS_ENDPOINT);
    }

    /**
     * Create card with additional details (desc, pos).
     * POST /cards?name=&idList=&desc=&pos=
     */
    public Response createCardWithDetails(String name, String listId, String desc, String pos) {
        var spec = requestFactory.authenticated()
                .queryParam("name", name)
                .queryParam("idList", listId);

        if (desc != null && !desc.isBlank()) {
            spec = spec.queryParam("desc", desc);
        }
        if (pos != null && !pos.isBlank()) {
            spec = spec.queryParam("pos", pos);
        }

        return spec.when()
                .post(CARDS_ENDPOINT);
    }

    /**
     * Create card without authentication – used by CARD_004.
     */
    public Response createCardWithoutAuth(String name, String listId) {
        return requestFactory.unauthenticated()
                .queryParam("name", name)
                .queryParam("idList", listId)
                .when()
                .post(CARDS_ENDPOINT);
    }

    /**
     * Create card without idList – used by CARD_005 negative scenario.
     */
    public Response createCardWithoutListId(String name) {
        return requestFactory.authenticated()
                .queryParam("name", name)
                .when()
                .post(CARDS_ENDPOINT);
    }

    /**
     * Convenience: return created card as model.
     */
    public CardModel createCardAsModel(String name, String listId) {
        Response response = createCard(name, listId);
        assertEquals(response.getStatusCode(), 200,
                "Expected 200 when creating a card, but got: "
                        + response.getStatusCode()
                        + " with body: " + response.asString());
        return response.as(CardModel.class);
    }

    public CardModel createCardWithDetailsAsModel(String name, String listId, String desc, String pos) {
        Response response = createCardWithDetails(name, listId, desc, pos);
        return response.as(CardModel.class);
    }

    // ---------- GET ----------

    /**
     * GET /cards/{id}
     */
    public Response getCardById(String cardId) {
        return requestFactory.authenticated()
                .pathParam("id", cardId)
                .when()
                .get(CARDS_ENDPOINT + "/{id}");
    }

    public CardModel getCardByIdAsModel(String cardId) {
        Response response = getCardById(cardId);
        return response.as(CardModel.class);
    }

    // ---------- UPDATE ----------

    /**
     * Update card name.
     * PUT /cards/{id}?name=
     */
    public Response updateCardName(String cardId, String newName) {
        return requestFactory.authenticated()
                .pathParam("id", cardId)
                .queryParam("name", newName)
                .when()
                .put(CARDS_ENDPOINT + "/{id}");
    }

    /**
     * Move card to another list.
     * PUT /cards/{id}?idList=<target_list_id>
     */
    public Response moveCardToList(String cardId, String newListId) {
        return requestFactory.authenticated()
                .pathParam("id", cardId)
                .queryParam("idList", newListId)
                .when()
                .put(CARDS_ENDPOINT + "/{id}");
    }

    /**
     * Update card with unsupported/invalid field parameter – used by CARD_014.
     */
    public Response updateCardWithUnsupportedField(String cardId, String fieldName, String value) {
        return requestFactory.authenticated()
                .pathParam("id", cardId)
                .queryParam(fieldName, value)
                .when()
                .put(CARDS_ENDPOINT + "/{id}");
    }

    // ---------- DELETE ----------

    /**
     * DELETE /cards/{id}
     */
    public Response deleteCard(String cardId) {
        return requestFactory.authenticated()
                .pathParam("id", cardId)
                .when()
                .delete(CARDS_ENDPOINT + "/{id}");
    }
}