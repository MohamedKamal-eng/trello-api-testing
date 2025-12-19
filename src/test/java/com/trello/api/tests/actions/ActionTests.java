package com.trello.api.tests.actions;

import com.trello.api.models.action.ActionModel;
import com.trello.api.models.board.BoardModel;
import com.trello.api.models.card.CardModel;
import com.trello.api.models.list.ListModel;
import com.trello.api.tests.base.BaseApiTest;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import static org.testng.Assert.*;

/**
 * ACTION module tests – mapped from ACTION sheet in Trello_API_All_TestCases_MultiSheet.xlsx.
 */
@Epic("Trello API")
@Feature("Action")
public class ActionTests extends BaseApiTest {

    // ============================================================
    // ACTION_001 – Get action details for valid action id (Positive, Medium)
    // ============================================================
    @Test(description = "ACTION_001 - Get action details for valid action id")
    @Story("ACTION_001 - Get action details for valid action id")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify that an action can be retrieved by its id.")
    public void ACTION_001_getActionDetailsForValidActionId() {

        // Precondition: board + list + card + comment to generate an action id
        String boardName = "API Board ACTION_001 - " + System.currentTimeMillis();
        Response boardResp = boardService.createBoard(boardName, null);
        assertEquals(boardResp.statusCode(), 200);
        BoardModel board = boardResp.as(BoardModel.class);
        registerBoardForCleanup(board.getId());
        assertNotNull(board.getId(), "Precondition: board id should not be null.");

        String listName = "API List ACTION_001 - " + System.currentTimeMillis();
        ListModel list = listService.createListAsModel(board.getId(), listName);
        assertNotNull(list.getId(), "Precondition: list id should not be null.");

        String cardName = "API Card ACTION_001 - " + System.currentTimeMillis();
        CardModel card = cardService.createCardAsModel(cardName, list.getId());
        assertNotNull(card.getId(), "Precondition: card id should not be null.");

        // Create a comment on the card to generate an action (type = commentCard)
        String commentText = "ACTION_001 comment";
        Response commentResp = commentService.addCommentToCard(card.getId(), commentText);
        assertEquals(commentResp.statusCode(), 200,
                "Precondition: adding comment should return 200.");

        String actionId = commentResp.jsonPath().getString("id");
        assertNotNull(actionId, "Precondition: action id from comment should not be null.");

        Response actionResp = actionService.getActionById(actionId);

        assertEquals(actionResp.statusCode(), 200,
                "Status code should be 200 for valid action id.");

        ActionModel action = actionResp.as(ActionModel.class);
        assertEquals(action.getId(), actionId,
                "Returned action id should match the requested id.");

        String type = actionResp.jsonPath().getString("type");
        assertNotNull(type, "Action type should not be null.");
        String dataCardId = actionResp.jsonPath().getString("data.card.id");
        assertEquals(dataCardId, card.getId(),
                "data.card.id should match the card id that triggered the action.");

        String dataText = actionResp.jsonPath().getString("data.text");
        assertEquals(dataText, commentText,
                "data.text should match the comment text.");
    }

    // ============================================================
    // ACTION_002 – Get action details with invalid id (Negative, Medium)
    // ============================================================
    @Test(description = "ACTION_002 - Get action details with invalid id")
    @Story("ACTION_002 - Get action details with invalid id")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify that retrieving action with invalid id returns error.")
    public void ACTION_002_getActionDetailsWithInvalidIdNotAllowed() {

        String invalidActionId = "invalidAction123";

        Response actionResp = actionService.getActionById(invalidActionId);

        int status = actionResp.statusCode();
        assertTrue(status == 400 || status == 404,
                "Expected 400 or 404 for invalid action id, but was " + status);

        String body = actionResp.getBody().asString();
        assertNotNull(body, "Error body should not be null for invalid action id.");
    }

    // ============================================================
    // ACTION_003 – Delete comment action with valid id (Positive, High)
    // ============================================================
    @Test(description = "ACTION_003 - Delete comment action with valid id")
    @Story("ACTION_003 - Delete comment action with valid id")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that a comment-type action can be deleted using its action id.")
    public void ACTION_003_deleteCommentActionWithValidId() {

        // Precondition: board + list + card + comment to generate a comment action id
        String boardName = "API Board ACTION_003 - " + System.currentTimeMillis();
        Response boardResp = boardService.createBoard(boardName, null);
        assertEquals(boardResp.statusCode(), 200);
        BoardModel board = boardResp.as(BoardModel.class);
        registerBoardForCleanup(board.getId());
        assertNotNull(board.getId());

        String listName = "API List ACTION_003 - " + System.currentTimeMillis();
        ListModel list = listService.createListAsModel(board.getId(), listName);
        assertNotNull(list.getId());

        String cardName = "API Card ACTION_003 - " + System.currentTimeMillis();
        CardModel card = cardService.createCardAsModel(cardName, list.getId());
        assertNotNull(card.getId());

        String commentText = "ACTION_003 comment to delete";
        Response commentResp = commentService.addCommentToCard(card.getId(), commentText);
        assertEquals(commentResp.statusCode(), 200);

        String actionId = commentResp.jsonPath().getString("id");
        assertNotNull(actionId, "Precondition: comment action id should not be null.");

        Response deleteResp = actionService.deleteAction(actionId);

        int deleteStatus = deleteResp.statusCode();
        assertTrue(deleteStatus == 200 || deleteStatus == 204,
                "Expected 200 or 204 when deleting existing comment action, but was " + deleteStatus);

        Response getResp = actionService.getActionById(actionId);
        int getStatus = getResp.statusCode();
        assertTrue(getStatus == 400 || getStatus == 404,
                "After delete, expected 400 or 404 when fetching action, but was " + getStatus);
    }

    // ============================================================
    // ACTION_004 – Delete action with invalid id (Negative, Medium)
    // ============================================================
    @Test(description = "ACTION_004 - Delete action with invalid id")
    @Story("ACTION_004 - Delete action with invalid id")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify that deleting an action with invalid id returns error.")
    public void ACTION_004_deleteActionWithInvalidIdNotAllowed() {

        String invalidActionId = "invalidAction123";

        Response deleteResp = actionService.deleteAction(invalidActionId);

        int status = deleteResp.statusCode();
        assertTrue(status == 400 || status == 404,
                "Expected 400 or 404 when deleting action with invalid id, but was " + status);

        String body = deleteResp.getBody().asString();
        assertNotNull(body, "Error body should not be null for invalid action delete.");
    }
}