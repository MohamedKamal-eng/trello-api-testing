package com.trello.api.tests.comments;

import com.trello.api.models.board.BoardModel;
import com.trello.api.models.card.CardModel;
import com.trello.api.models.list.ListModel;
import com.trello.api.tests.base.BaseApiTest;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import static org.testng.Assert.*;

/**
 * COMMENT module tests – mapped from COMMENT sheet in Trello_API_All_TestCases_MultiSheet.xlsx.
 *
 * Tests only call services:
 *  - BoardService, ListService, CardService for preconditions
 *  - CommentService for comment actions
 */
@Epic("Trello API")
@Feature("Comment")
public class CommentTests extends BaseApiTest {

    // ============================================================
    // COMMENT_001 – Add comment to existing card (Positive, High)
    // ============================================================
    @Test(description = "COMMENT_001 - Add comment to existing card")
    @Story("COMMENT_001 - Add comment to existing card")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that a comment can be added to an existing card.")
    public void COMMENT_001_addCommentToExistingCard() {

        // Precondition: board + list + card
        String boardName = "API Board for COMMENT_001 - " + System.currentTimeMillis();
        Response boardResponse = boardService.createBoard(boardName, null);
        assertEquals(boardResponse.statusCode(), 200, "Precondition: board creation should return 200.");
        BoardModel board = boardResponse.as(BoardModel.class);
        registerBoardForCleanup(board.getId());
        assertNotNull(board.getId(), "Precondition: board id should not be null.");

        String listName = "API List for COMMENT_001 - " + System.currentTimeMillis();
        ListModel list = listService.createListAsModel(board.getId(), listName);
        assertNotNull(list.getId(), "Precondition: list id should not be null.");

        String cardName = "API Card for COMMENT_001 - " + System.currentTimeMillis();
        CardModel card = cardService.createCardAsModel(cardName, list.getId());
        assertNotNull(card.getId(), "Precondition: card id should not be null.");

        String commentText = "API comment text";
        Response commentResponse = commentService.addCommentToCard(card.getId(), commentText);

        assertEquals(commentResponse.statusCode(), 200,
                "Status code should be 200 when adding comment to existing card.");

        String actionId = commentResponse.jsonPath().getString("id");
        assertNotNull(actionId, "Action id for the comment should not be null.");

        String type = commentResponse.jsonPath().getString("type");
        assertEquals(type, "commentCard",
                "Action type should be 'commentCard' for comment actions.");

        String dataCardId = commentResponse.jsonPath().getString("data.card.id");
        assertEquals(dataCardId, card.getId(),
                "data.card.id should match the commented card id.");

        String dataText = commentResponse.jsonPath().getString("data.text");
        assertEquals(dataText, commentText,
                "Comment text in the action should match the sent text.");
    }

    // ============================================================
    // COMMENT_002 – Add comment with empty text (Negative, High)
    // ============================================================
    @Test(description = "COMMENT_002 - Add comment with empty text")
    @Story("COMMENT_002 - Add comment with empty text")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that adding a comment with empty text is rejected.")
    public void COMMENT_002_addCommentWithEmptyTextNotAllowed() {

        // Precondition: board + list + card
        String boardName = "API Board for COMMENT_002 - " + System.currentTimeMillis();
        Response boardResponse = boardService.createBoard(boardName, null);
        assertEquals(boardResponse.statusCode(), 200);
        BoardModel board = boardResponse.as(BoardModel.class);
        registerBoardForCleanup(board.getId());
        assertNotNull(board.getId());

        String listName = "API List for COMMENT_002 - " + System.currentTimeMillis();
        ListModel list = listService.createListAsModel(board.getId(), listName);
        assertNotNull(list.getId());

        String cardName = "API Card for COMMENT_002 - " + System.currentTimeMillis();
        CardModel card = cardService.createCardAsModel(cardName, list.getId());
        assertNotNull(card.getId());

        Response commentResponse = commentService.addCommentWithEmptyText(card.getId());

        int status = commentResponse.statusCode();
        assertEquals(status, 400,
                "Expected 400 for empty comment text (adjust if Trello uses another documented code).");

        String body = commentResponse.getBody().asString();
        assertNotNull(body, "Error body should not be null for invalid comment text.");
    }

    // ============================================================
    // COMMENT_003 – Add comment to invalid card id (Negative, High)
    // ============================================================
    @Test(description = "COMMENT_003 - Add comment to invalid card id")
    @Story("COMMENT_003 - Add comment to invalid card id")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that adding a comment to an invalid card id fails.")
    public void COMMENT_003_addCommentToInvalidCardIdNotAllowed() {

        String invalidCardId = "invalidCard123";
        String commentText = "Comment to invalid card";

        Response commentResponse = commentService.addCommentToCard(invalidCardId, commentText);

        int status = commentResponse.statusCode();
        assertTrue(status == 400 || status == 404,
                "Expected 400 or 404 for invalid card id, but was " + status);

        String body = commentResponse.getBody().asString();
        assertNotNull(body, "Error body should not be null for invalid card id.");

        String contentType = commentResponse.getContentType();
        assertNotNull(contentType, "Content-Type should be present for error response.");
        assertFalse(contentType.toLowerCase().contains("application/json"),
                "Error response for invalid card id should not be a JSON action object.");
    }

    // ============================================================
    // COMMENT_004 – Add comment without authentication (Negative, High)
    // ============================================================
    @Test(description = "COMMENT_004 - Add comment without authentication")
    @Story("COMMENT_004 - Add comment without authentication")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that adding a comment without authentication is rejected.")
    public void COMMENT_004_addCommentWithoutAuthenticationNotAllowed() {

        // Precondition: valid card id
        String boardName = "API Board for COMMENT_004 - " + System.currentTimeMillis();
        Response boardResponse = boardService.createBoard(boardName, null);
        assertEquals(boardResponse.statusCode(), 200);
        BoardModel board = boardResponse.as(BoardModel.class);
        registerBoardForCleanup(board.getId());
        assertNotNull(board.getId());

        String listName = "API List for COMMENT_004 - " + System.currentTimeMillis();
        ListModel list = listService.createListAsModel(board.getId(), listName);
        assertNotNull(list.getId());

        String cardName = "API Card for COMMENT_004 - " + System.currentTimeMillis();
        CardModel card = cardService.createCardAsModel(cardName, list.getId());
        assertNotNull(card.getId());

        Response commentResponse =
                commentService.addCommentToCardWithoutAuth(card.getId(), "Comment without auth");

        int status = commentResponse.statusCode();
        assertTrue(status == 401 || status == 403,
                "Expected 401 or 403 for unauthenticated request, but was " + status);

        String body = commentResponse.getBody().asString();
        assertNotNull(body, "Error body should not be null for unauthenticated comment request.");
    }

    // ============================================================
    // COMMENT_005 – Delete existing comment by action id (Positive, High)
    // ============================================================
    @Test(description = "COMMENT_005 - Delete existing comment by action id")
    @Story("COMMENT_005 - Delete existing comment by action id")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that an existing comment action can be deleted using its action id.")
    public void COMMENT_005_deleteExistingCommentByActionId() {

        // Precondition: board + list + card + comment (so we have an action id)
        String boardName = "API Board for COMMENT_005 - " + System.currentTimeMillis();
        Response boardResponse = boardService.createBoard(boardName, null);
        assertEquals(boardResponse.statusCode(), 200);
        BoardModel board = boardResponse.as(BoardModel.class);
        registerBoardForCleanup(board.getId());
        assertNotNull(board.getId());

        String listName = "API List for COMMENT_005 - " + System.currentTimeMillis();
        ListModel list = listService.createListAsModel(board.getId(), listName);
        assertNotNull(list.getId());

        String cardName = "API Card for COMMENT_005 - " + System.currentTimeMillis();
        CardModel card = cardService.createCardAsModel(cardName, list.getId());
        assertNotNull(card.getId());

        Response commentResponse =
                commentService.addCommentToCard(card.getId(), "Comment to delete COMMENT_005");
        assertEquals(commentResponse.statusCode(), 200,
                "Precondition: adding comment should return 200.");

        String actionId = commentResponse.jsonPath().getString("id");
        assertNotNull(actionId, "Precondition: comment action id should not be null.");

        Response deleteResponse = commentService.deleteCommentAction(actionId);

        int deleteStatus = deleteResponse.statusCode();
        assertTrue(deleteStatus == 200 || deleteStatus == 204,
                "Expected 200 or 204 when deleting existing comment action, but was " + deleteStatus);

        Response getResponse = commentService.getActionById(actionId);
        int getStatus = getResponse.statusCode();
        assertTrue(getStatus == 400 || getStatus == 404,
                "After delete, expected 400 or 404 when fetching comment action, but was " + getStatus);
    }

    // ============================================================
    // COMMENT_006 – Delete comment with invalid action id (Negative, Medium)
    // ============================================================
    @Test(description = "COMMENT_006 - Delete comment with invalid action id")
    @Story("COMMENT_006 - Delete comment with invalid action id")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify that deleting a comment with invalid action id returns error.")
    public void COMMENT_006_deleteCommentWithInvalidActionIdNotAllowed() {

        String invalidActionId = "invalidAction123";

        Response response = commentService.deleteCommentAction(invalidActionId);

        int status = response.statusCode();
        assertTrue(status == 400 || status == 404,
                "Expected 400 or 404 when deleting comment with invalid action id, but was " + status);

        String body = response.getBody().asString();
        assertNotNull(body, "Error body should not be null for invalid action id delete.");
    }
}