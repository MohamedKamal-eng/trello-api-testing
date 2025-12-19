package com.trello.api.tests.boards;

import com.trello.api.models.board.BoardModel;
import com.trello.api.models.card.CardModel;
import com.trello.api.models.list.ListModel;
import com.trello.api.tests.base.BaseApiTest;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import java.util.List;

import static org.testng.Assert.*;

/**
 * BOARD module tests – mapped from BOARD sheet in Trello_API_All_TestCases_MultiSheet.xlsx.
 *
 * NOTE: This class contains ONLY test methods.
 * All helpers and HTTP logic live in services (BoardService, ListService, CardService).
 */
@Epic("Trello API")
@Feature("Board")
public class BoardTests extends BaseApiTest {

    // -----------------------------
    // BOARD_001 - Create board with valid name
    // -----------------------------
    @Test(description = "BOARD_001 - Create board with valid name")
    @Story("BOARD_001 - Create board with valid name")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that a new board can be created successfully when a valid name is provided.")
    public void BOARD_001_createBoardWithValidName() {

        String boardName = "API Board - " + System.currentTimeMillis();

        Response response = boardService.createBoard(boardName, null);

        assertEquals(response.statusCode(), 200, "Status code should be 200 for valid board creation.");

        BoardModel createdBoard = response.as(BoardModel.class);
        registerBoardForCleanup(createdBoard.getId());

        assertNotNull(createdBoard.getId(), "Board id should be present.");
        assertEquals(createdBoard.getName(), boardName, "Board name should match the requested name.");
    }

    // -----------------------------
    // BOARD_002 - Create board with name and description
    // -----------------------------
    @Test(description = "BOARD_002 - Create board with name and description")
    @Story("BOARD_002 - Create board with name and description")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify that a board can be created with both name and description.")
    public void BOARD_002_createBoardWithNameAndDescription() {

        String boardName = "API Board With Desc - " + System.currentTimeMillis();
        String boardDesc = "Board created via API for BOARD_002 test.";

        Response response = boardService.createBoard(boardName, boardDesc);

        assertEquals(response.statusCode(), 200, "Status code should be 200 for valid board creation.");

        BoardModel createdBoard = response.as(BoardModel.class);
        registerBoardForCleanup(createdBoard.getId());

        assertNotNull(createdBoard.getId(), "Board id should be present.");
        assertEquals(createdBoard.getName(), boardName, "Board name should match input.");
        assertEquals(createdBoard.getDesc(), boardDesc, "Board description should match input.");
    }

    // -----------------------------
    // BOARD_003 - Create board with empty name (negative)
    // -----------------------------
    @Test(description = "BOARD_003 - Create board with empty name (negative)")
    @Story("BOARD_003 - Create board with empty name")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that creating a board with empty name is not allowed and returns an error.")
    public void BOARD_003_createBoardWithEmptyNameNotAllowed() {

        Response response = boardService.createBoard("", null);

        int status = response.statusCode();
        assertEquals(status, 400,
                "Expected status code 400 for empty board name. " +
                        "If Trello uses a different documented code, adjust this assertion.");

        String body = response.getBody().asString();
        assertNotNull(body, "Error body should not be null for invalid request.");

        BoardModel board = response.as(BoardModel.class);
        assertNull(board.getId(), "No valid board id should be returned when name is empty.");
    }

    // -----------------------------
    // BOARD_004 - Create board without authentication (negative)
    // -----------------------------
    @Test(description = "BOARD_004 - Create board without authentication (negative)")
    @Story("BOARD_004 - Create board without authentication")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that creating a board without authentication (no key/token) is rejected.")
    public void BOARD_004_createBoardWithoutAuthenticationNotAllowed() {

        String boardName = "API Board No Auth - " + System.currentTimeMillis();

        Response response = boardService.createBoardWithoutAuth(boardName, null);

        int status = response.statusCode();
        assertTrue(status == 401 || status == 403,
                "Expected 401 or 403 for unauthenticated request, but was " + status);

        String body = response.getBody().asString();
        assertNotNull(body, "Error body should not be null for unauthorized request.");
    }

    // -----------------------------
    // BOARD_005 - Get board by valid id
    // -----------------------------
    @Test(description = "BOARD_005 - Get board by valid id")
    @Story("BOARD_005 - Get board by valid id")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that an existing board can be retrieved by its valid id.")
    public void BOARD_005_getBoardByValidId() {

        String boardName = "API Board For Get - " + System.currentTimeMillis();
        String desc = "Board for BOARD_005 get-by-id test";

        BoardModel created = boardService.createBoardAsModel(boardName, desc);

        assertNotNull(created.getId(), "Precondition: created board id should not be null.");

        Response getResponse = boardService.getBoardById(created.getId());

        assertEquals(getResponse.statusCode(), 200, "Status code should be 200 for valid get-by-id.");

        BoardModel fetched = getResponse.as(BoardModel.class);

        assertEquals(fetched.getId(), created.getId(), "Fetched id should match created id.");
        assertEquals(fetched.getName(), boardName, "Fetched name should match the original name.");
        assertEquals(fetched.getDesc(), desc, "Fetched description should match the original description.");
    }

    // -----------------------------
    // BOARD_006 - Get board with invalid id (negative)
    // -----------------------------
    @Test(description = "BOARD_006 - Get board with invalid id (negative)")
    @Story("BOARD_006 - Get board with invalid id")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify that retrieving a board with invalid/non-existing id returns an error.")
    public void BOARD_006_getBoardWithInvalidIdNotFound() {

        String invalidId = "invalid12345";

        Response response = boardService.getBoardById(invalidId);

        int status = response.statusCode();
        assertTrue(status == 400 || status == 404,
                "Expected 400 or 404 for invalid board id, but was " + status);

        String body = response.getBody().asString();
        assertNotNull(body, "Error body should not be null for invalid board id.");
    }

    // -----------------------------
    // BOARD_007 - Update board name with valid id
    // -----------------------------
    @Test(description = "BOARD_007 - Update board name with valid id")
    @Story("BOARD_007 - Update board name with valid id")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that an existing board's name can be updated when a valid id is used.")
    public void BOARD_007_updateBoardNameWithValidId() {

        String originalName = "API Board Original - " + System.currentTimeMillis();
        BoardModel created = boardService.createBoardAsModel(originalName, null);

        assertNotNull(created.getId(), "Precondition: created board id should not be null.");

        String newName = "API Board Updated - " + System.currentTimeMillis();

        Response updateResponse = boardService.updateBoardName(created.getId(), newName);

        assertEquals(updateResponse.statusCode(), 200,
                "Status code should be 200 for valid board update.");

        BoardModel updatedBoard = updateResponse.as(BoardModel.class);

        assertEquals(updatedBoard.getId(), created.getId(), "Board id should remain the same after update.");
        assertEquals(updatedBoard.getName(), newName, "Board name should be updated.");

        Response getResponse = boardService.getBoardById(created.getId());
        assertEquals(getResponse.statusCode(), 200, "GET after update should still be 200.");

        BoardModel fetched = getResponse.as(BoardModel.class);
        assertEquals(fetched.getName(), newName, "Subsequent GET should return the updated name.");
    }

    // -----------------------------
    // BOARD_008 - Update board with invalid id (negative)
    // -----------------------------
    @Test(description = "BOARD_008 - Update board with invalid id (negative)")
    @Story("BOARD_008 - Update board with invalid id")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify that updating a board with invalid/non-existing id returns an error.")
    public void BOARD_008_updateBoardWithInvalidIdNotAllowed() {

        String invalidId = "invalid12345";

        Response response = boardService.updateBoardName(invalidId, "Any Name");

        int status = response.statusCode();
        // Excel: 400 or 404
        assertTrue(status == 400 || status == 404,
                "Expected 400 or 404 when updating board with invalid id, but was " + status);

        String body = response.getBody().asString();
        assertNotNull(body, "Error body should not be null for invalid board update.");
    }

    // -----------------------------
    // BOARD_009 - Delete board with valid id
    // -----------------------------
    @Test(description = "BOARD_009 - Delete board with valid id")
    @Story("BOARD_009 - Delete board with valid id")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that a board can be deleted successfully when a valid id is provided.")
    public void BOARD_009_deleteBoardWithValidId() {

        String boardName = "API Board To Delete - " + System.currentTimeMillis();
        BoardModel created = boardService.createBoardAsModel(boardName, null);

        assertNotNull(created.getId(), "Precondition: created board id should not be null.");

        Response deleteResponse = boardService.deleteBoard(created.getId());

        int deleteStatus = deleteResponse.statusCode();
        assertTrue(deleteStatus == 200 || deleteStatus == 204,
                "Expected 200 or 204 when deleting existing board, but was " + deleteStatus);

        Response getResponse = boardService.getBoardById(created.getId());
        int getStatus = getResponse.statusCode();

        assertTrue(getStatus == 400 || getStatus == 404,
                "After delete, expected 400 or 404 when fetching board, but was " + getStatus);
    }

    // -----------------------------
    // BOARD_010 - Delete board with invalid id (negative)
    // -----------------------------
    @Test(description = "BOARD_010 - Delete board with invalid id (negative)")
    @Story("BOARD_010 - Delete board with invalid id")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify that deleting a board with invalid/non-existing id returns an error.")
    public void BOARD_010_deleteBoardWithInvalidIdNotAllowed() {

        String invalidId = "invalid12345";

        Response response = boardService.deleteBoard(invalidId);

        int status = response.statusCode();
        assertTrue(status == 400 || status == 404,
                "Expected 400 or 404 when deleting board with invalid id, but was " + status);

        String body = response.getBody().asString();
        assertNotNull(body, "Error body should not be null for invalid delete.");
    }

    // -----------------------------
    // BOARD_011 - Get all lists for existing board
    // -----------------------------
    @Test(description = "BOARD_011 - Get all lists for existing board")
    @Story("BOARD_011 - Get all lists for existing board")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify that all lists for an existing board can be retrieved.")
    public void BOARD_011_getAllListsForExistingBoard() {

        String boardName = "API Board With Lists - " + System.currentTimeMillis();
        BoardModel createdBoard = boardService.createBoardAsModel(boardName, null);

        assertNotNull(createdBoard.getId(), "Precondition: created board id should not be null.");

        // Precondition: create some lists on the board
        ListModel list1 = listService.createListAsModel(createdBoard.getId(), "API List 1");
        ListModel list2 = listService.createListAsModel(createdBoard.getId(), "API List 2");

        assertNotNull(list1.getId(), "Precondition: list1 id should not be null.");
        assertNotNull(list2.getId(), "Precondition: list2 id should not be null.");

        Response response = boardService.getBoardListsRaw(createdBoard.getId());

        assertEquals(response.statusCode(), 200,
                "Status code should be 200 when retrieving lists for existing board.");

        List<ListModel> lists = response.jsonPath().getList("", ListModel.class);

        assertNotNull(lists, "Lists array should not be null.");
        assertFalse(lists.isEmpty(), "Lists array should not be empty.");

        for (ListModel list : lists) {
            assertEquals(list.getIdBoard(), createdBoard.getId(),
                    "Each list should belong to the requested board.");
        }
    }

    // -----------------------------
    // BOARD_012 - Get all cards for existing board
    // -----------------------------
    @Test(description = "BOARD_012 - Get all cards for existing board")
    @Story("BOARD_012 - Get all cards for existing board")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify that all cards for an existing board can be retrieved.")
    public void BOARD_012_getAllCardsForExistingBoard() {

        String boardName = "API Board With Cards - " + System.currentTimeMillis();
        BoardModel createdBoard = boardService.createBoardAsModel(boardName, null);

        assertNotNull(createdBoard.getId(), "Precondition: created board id should not be null.");

        // Precondition: create a list and some cards on that board
        ListModel list = listService.createListAsModel(createdBoard.getId(), "API Cards List");
        assertNotNull(list.getId(), "Precondition: list id should not be null.");

        CardModel card1 = cardService.createCardAsModel("API Card 1",list.getId());
        CardModel card2 = cardService.createCardAsModel("API Card 2",list.getId());

        assertNotNull(card1.getId(), "Precondition: card1 id should not be null.");
        assertNotNull(card2.getId(), "Precondition: card2 id should not be null.");

        Response response = boardService.getBoardCardsRaw(createdBoard.getId());

        assertEquals(response.statusCode(), 200,
                "Status code should be 200 when retrieving cards for existing board.");

        List<CardModel> cards = response.jsonPath().getList("", CardModel.class);

        assertNotNull(cards, "Cards array should not be null.");
        assertFalse(cards.isEmpty(), "Cards array should not be empty.");

        for (CardModel card : cards) {
            assertEquals(card.getIdBoard(), createdBoard.getId(),
                    "Each card should belong to the requested board.");
        }
    }
}