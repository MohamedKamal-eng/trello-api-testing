package com.trello.api.services;

import com.trello.api.core.BaseService;
import com.trello.api.core.RequestFactory;
import com.trello.api.models.board.BoardModel;
import com.trello.api.models.card.CardModel;
import com.trello.api.models.list.ListModel;
import io.restassured.response.Response;

import java.util.List;


/**
 * Service wrapper around Trello Board endpoints.
 * Tests should ONLY call this layer (not RestAssured directly).
 */
public class BoardService extends BaseService {

    private static final String BOARDS_ENDPOINT = "/boards";

    public BoardService(RequestFactory requestFactory) {
        super(requestFactory);
    }

    // ---------- CREATE ----------

    public Response createBoard(String name, String desc) {
        var spec = requestFactory.authenticated()
                .queryParam("name", name);

        if (desc != null && !desc.isBlank()) {
            spec = spec.queryParam("desc", desc);
        }

        return spec.when()
                .post(BOARDS_ENDPOINT);
    }

    public Response createBoardWithoutAuth(String name, String desc) {
        var spec = requestFactory.unauthenticated()
                .queryParam("name", name);

        if (desc != null && !desc.isBlank()) {
            spec = spec.queryParam("desc", desc);
        }

        return spec.when()
                .post(BOARDS_ENDPOINT);
    }

    public BoardModel createBoardAsModel(String name, String desc) {
        Response response = createBoard(name, desc);
        return response.as(BoardModel.class);
    }

    // ---------- GET ----------

    public Response getBoardById(String boardId) {
        return requestFactory.authenticated()
                .pathParam("id", boardId)
                .when()
                .get(BOARDS_ENDPOINT + "/{id}");
    }

    public BoardModel getBoardByIdAsModel(String boardId) {
        Response response = getBoardById(boardId);
        return response.as(BoardModel.class);
    }

    // ---------- UPDATE ----------

    public Response updateBoardName(String boardId, String newName) {
        return requestFactory.authenticated()
                .pathParam("id", boardId)
                .queryParam("name", newName)
                .when()
                .put(BOARDS_ENDPOINT + "/{id}");
    }

    // ---------- DELETE ----------

    public Response deleteBoard(String boardId) {
        return requestFactory.authenticated()
                .pathParam("id", boardId)
                .when()
                .delete(BOARDS_ENDPOINT + "/{id}");
    }

    // ---------- RELATED RESOURCES (LISTS & CARDS) ----------

    public Response getBoardListsRaw(String boardId) {
        return requestFactory.authenticated()
                .pathParam("id", boardId)
                .when()
                .get(BOARDS_ENDPOINT + "/{id}/lists");
    }

    public List<ListModel> getBoardLists(String boardId) {
        Response response = getBoardListsRaw(boardId);
        return response.jsonPath().getList("", ListModel.class);
    }

    public Response getBoardCardsRaw(String boardId) {
        return requestFactory.authenticated()
                .pathParam("id", boardId)
                .when()
                .get(BOARDS_ENDPOINT + "/{id}/cards");
    }

    public List<CardModel> getBoardCards(String boardId) {
        Response response = getBoardCardsRaw(boardId);
        return response.jsonPath().getList("", CardModel.class);
    }
}