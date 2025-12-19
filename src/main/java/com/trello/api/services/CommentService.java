package com.trello.api.services;

import com.trello.api.core.BaseService;
import com.trello.api.core.RequestFactory;
import io.restassured.response.Response;

/**
 * Service for Trello comment-related endpoints.
 * - Add comment:  POST /cards/{id}/actions/comments?text=
 * - Delete comment: DELETE /actions/{id}
 */
public class CommentService extends BaseService {

    private static final String CARDS_ENDPOINT   = "/cards";
    private static final String ACTIONS_ENDPOINT = "/actions";

    public CommentService(RequestFactory requestFactory) {
        super(requestFactory);
    }

    // ---------- CREATE COMMENT ----------

    /**
     * Add comment to a card (authenticated).
     * POST /cards/{id}/actions/comments?text=
     */
    public Response addCommentToCard(String cardId, String text) {
        return requestFactory.authenticated()
                .pathParam("id", cardId)
                .queryParam("text", text)
                .when()
                .post(CARDS_ENDPOINT + "/{id}/actions/comments");
    }

    /**
     * Add comment with empty text – same as addCommentToCard but text = "".
     */
    public Response addCommentWithEmptyText(String cardId) {
        return addCommentToCard(cardId, "");
    }

    /**
     * Add comment to a card WITHOUT authentication (used by COMMENT_004).
     */
    public Response addCommentToCardWithoutAuth(String cardId, String text) {
        return requestFactory.unauthenticated()
                .pathParam("id", cardId)
                .queryParam("text", text)
                .when()
                .post(CARDS_ENDPOINT + "/{id}/actions/comments");
    }

    // ---------- COMMENT MANAGEMENT ----------

    /**
     * Delete a comment action by its action id.
     * DELETE /actions/{id}
     */
    public Response deleteCommentAction(String actionId) {
        return requestFactory.authenticated()
                .pathParam("id", actionId)
                .when()
                .delete(ACTIONS_ENDPOINT + "/{id}");
    }

    /**
     * GET an action by id – used in COMMENT_005 to verify deletion.
     * GET /actions/{id}
     */
    public Response getActionById(String actionId) {
        return requestFactory.authenticated()
                .pathParam("id", actionId)
                .when()
                .get(ACTIONS_ENDPOINT + "/{id}");
    }
}