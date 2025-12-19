package com.trello.api.tests.lists;

import com.trello.api.models.board.BoardModel;
import com.trello.api.models.list.ListModel;
import com.trello.api.tests.base.BaseApiTest;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import static org.testng.Assert.*;

/**
 * LIST module tests – mapped from LIST sheet in Trello_API_All_TestCases_MultiSheet.xlsx.
 * This class contains ONLY test methods.
 * All HTTP logic lives inside BoardService and ListService.
 */
@Epic("Trello API")
@Feature("List")
public class ListTests extends BaseApiTest {

    // ============================================================
    // LIST_001 – Create list on existing board (Positive, High)
    // ============================================================
    @Test(description = "LIST_001 - Create list on existing board")
    @Story("LIST_001 - Create list on existing board")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that a new list can be created on an existing board when valid data is provided.")
    public void LIST_001_createListOnExistingBoard() {

        // Precondition: a valid board exists
        String boardName = "API Board for LIST_001 - " + System.currentTimeMillis();
        Response createBoardResponse = boardService.createBoard(boardName, null);

        assertEquals(createBoardResponse.statusCode(), 200,
                "Precondition: board creation should return 200.");

        BoardModel createdBoard = createBoardResponse.as(BoardModel.class);
        registerBoardForCleanup(createdBoard.getId());
        assertNotNull(createdBoard.getId(), "Precondition: board id should not be null.");

        String listName = "API List LIST_001 - " + System.currentTimeMillis();
        Response createListResponse = listService.createList(createdBoard.getId(), listName);

        assertEquals(createListResponse.statusCode(), 200,
                "Status code should be 200 when creating a list on existing board.");

        ListModel createdList = createListResponse.as(ListModel.class);

        assertNotNull(createdList.getId(), "List id should be present.");
        assertEquals(createdList.getName(), listName, "List name should match input.");
        assertEquals(createdList.getIdBoard(), createdBoard.getId(),
                "idBoard should equal the board id used in the request.");
    }

    // ============================================================
    // LIST_002 – Create list with empty name (Negative, High)
    // ============================================================
    @Test(description = "LIST_002 - Create list with empty name (negative)")
    @Story("LIST_002 - Create list with empty name")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that creating a list with an empty name is not allowed and returns a validation error.")
    public void LIST_002_createListWithEmptyNameNotAllowed() {

        String boardName = "API Board for LIST_002 - " + System.currentTimeMillis();
        Response createBoardResponse = boardService.createBoard(boardName, null);

        assertEquals(createBoardResponse.statusCode(), 200,
                "Precondition: board creation should return 200.");

        BoardModel createdBoard = createBoardResponse.as(BoardModel.class);
        registerBoardForCleanup(createdBoard.getId());
        assertNotNull(createdBoard.getId(), "Precondition: board id should not be null.");

        Response createListResponse = listService.createList(createdBoard.getId(), "");

        int status = createListResponse.statusCode();
        assertEquals(status, 400,
                "Expected 400 for empty list name (adjust if Trello uses another documented code).");

        String body = createListResponse.getBody().asString();
        assertNotNull(body, "Error body should not be null for invalid request.");

        String contentType = createListResponse.getContentType();
        assertNotNull(contentType, "Content-Type should be present for error response.");
        assertFalse(contentType.toLowerCase().contains("application/json"),
                "Error response for invalid list name should not be a valid JSON list object.");
    }

    // ============================================================
    // LIST_003 – Create list on invalid board id (Negative, High)
    // ============================================================
    @Test(description = "LIST_003 - Create list on invalid board id (negative)")
    @Story("LIST_003 - Create list on invalid board id")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that creating a list on an invalid/non-existent board id fails.")
    public void LIST_003_createListOnInvalidBoardIdNotAllowed() {

        String invalidBoardId = "invalidBoard12345";

        Response createListResponse =
                listService.createList(invalidBoardId, "List on invalid board");

        int status = createListResponse.statusCode();
        assertTrue(status == 400 || status == 404,
                "Expected 400 or 404 for invalid board id, but was " + status);

        String body = createListResponse.getBody().asString();
        assertNotNull(body, "Error body should not be null for invalid board id.");

        String contentType = createListResponse.getContentType();
        assertNotNull(contentType, "Content-Type should be present for error response.");
        assertFalse(contentType.toLowerCase().contains("application/json"),
                "Error response for invalid list name should not be a valid JSON list object.");
    }

    // ============================================================
    // LIST_004 – Get list by valid id (Positive, High)
    // ============================================================
    @Test(description = "LIST_004 - Get list by valid id")
    @Story("LIST_004 - Get list by valid id")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that an existing list can be retrieved using a valid list id.")
    public void LIST_004_getListByValidId() {

        String boardName = "API Board for LIST_004 - " + System.currentTimeMillis();
        Response createBoardResponse = boardService.createBoard(boardName, null);
        assertEquals(createBoardResponse.statusCode(), 200,
                "Precondition: board creation should return 200.");
        BoardModel createdBoard = createBoardResponse.as(BoardModel.class);
        registerBoardForCleanup(createdBoard.getId());
        assertNotNull(createdBoard.getId(), "Precondition: board id should not be null.");

        String listName = "API List LIST_004 - " + System.currentTimeMillis();
        ListModel createdList = listService.createListAsModel(createdBoard.getId(), listName);
        assertNotNull(createdList.getId(), "Precondition: list id should not be null.");

        Response getListResponse = listService.getListById(createdList.getId());

        assertEquals(getListResponse.statusCode(), 200,
                "Status code should be 200 for valid list id.");

        ListModel fetchedList = getListResponse.as(ListModel.class);

        assertEquals(fetchedList.getId(), createdList.getId(),
                "Fetched list id should match created list id.");
        assertEquals(fetchedList.getName(), listName,
                "Fetched list name should match the original list name.");
        assertEquals(fetchedList.getIdBoard(), createdBoard.getId(),
                "Fetched idBoard should match the original board id.");
    }

    // ============================================================
    // LIST_005 – Get list with invalid id (Negative, Medium)
    // ============================================================
    @Test(description = "LIST_005 - Get list with invalid id (negative)")
    @Story("LIST_005 - Get list with invalid id")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify that retrieving a list with an invalid id returns an error.")
    public void LIST_005_getListWithInvalidIdNotFound() {

        String invalidListId = "invalidList12345";

        Response response = listService.getListById(invalidListId);

        int status = response.statusCode();
        assertTrue(status == 400 || status == 404,
                "Expected 400 or 404 for invalid list id, but was " + status);

        String body = response.getBody().asString();
        assertNotNull(body, "Error body should not be null for invalid list id.");
    }

    // ============================================================
    // LIST_006 – Update list name with valid id (Positive, High)
    // ============================================================
    @Test(description = "LIST_006 - Update list name with valid id")
    @Story("LIST_006 - Update list name with valid id")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that an existing list's name can be updated when a valid id is used.")
    public void LIST_006_updateListNameWithValidId() {

        // Precondition: existing board + list
        String boardName = "API Board for LIST_006 - " + System.currentTimeMillis();
        Response createBoardResponse = boardService.createBoard(boardName, null);
        assertEquals(createBoardResponse.statusCode(), 200,
                "Precondition: board creation should return 200.");
        BoardModel createdBoard = createBoardResponse.as(BoardModel.class);
        registerBoardForCleanup(createdBoard.getId());
        assertNotNull(createdBoard.getId(), "Precondition: board id should not be null.");

        String originalListName = "API List Original LIST_006 - " + System.currentTimeMillis();
        ListModel createdList = listService.createListAsModel(createdBoard.getId(), originalListName);
        assertNotNull(createdList.getId(), "Precondition: list id should not be null.");

        String newListName = "API List Updated LIST_006 - " + System.currentTimeMillis();
        Response updateResponse = listService.updateListName(createdList.getId(), newListName);

        assertEquals(updateResponse.statusCode(), 200,
                "Status code should be 200 for valid list update.");

        ListModel updatedList = updateResponse.as(ListModel.class);

        assertEquals(updatedList.getId(), createdList.getId(),
                "List id should remain the same after update.");
        assertEquals(updatedList.getName(), newListName,
                "List name should be updated to the new value.");

        Response getResponse = listService.getListById(createdList.getId());
        assertEquals(getResponse.statusCode(), 200,
                "GET after update should return 200.");
        ListModel fetched = getResponse.as(ListModel.class);
        assertEquals(fetched.getName(), newListName,
                "Fetched name after update should match the new list name.");
    }

    // ============================================================
    // LIST_007 – Update list with invalid id (Negative, Medium)
    // ============================================================
    @Test(description = "LIST_007 - Update list with invalid id (negative)")
    @Story("LIST_007 - Update list with invalid id")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify that updating a list with invalid/non-existing id returns an error.")
    public void LIST_007_updateListWithInvalidIdNotAllowed() {

        String invalidListId = "invalidList12345";

        Response updateResponse = listService.updateListName(invalidListId, "Any Name");

        int status = updateResponse.statusCode();
        assertTrue(status == 400 || status == 404,
                "Expected 400 or 404 when updating list with invalid id, but was " + status);

        String body = updateResponse.getBody().asString();
        assertNotNull(body, "Error body should not be null for invalid list update.");
    }

    // ============================================================
    // LIST_008 – Archive list by setting closed=true (Positive, Medium)
    // ============================================================
    @Test(description = "LIST_008 - Archive list by setting closed=true")
    @Story("LIST_008 - Archive list by setting closed=true")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify that a list can be archived by setting closed = true.")
    public void LIST_008_archiveListBySettingClosedTrue() {

        String boardName = "API Board for LIST_008 - " + System.currentTimeMillis();
        Response createBoardResponse = boardService.createBoard(boardName, null);
        assertEquals(createBoardResponse.statusCode(), 200,
                "Precondition: board creation should return 200.");
        BoardModel createdBoard = createBoardResponse.as(BoardModel.class);
        registerBoardForCleanup(createdBoard.getId());
        assertNotNull(createdBoard.getId(), "Precondition: board id should not be null.");

        String listName = "API List LIST_008 - " + System.currentTimeMillis();
        ListModel createdList = listService.createListAsModel(createdBoard.getId(), listName);
        assertNotNull(createdList.getId(), "Precondition: list id should not be null.");
        assertEquals(createdList.getClosed(), Boolean.FALSE,
                "Precondition: newly created list should be open (closed=false) – adjust if Trello differs.");

        Response archiveResponse = listService.setListClosed(createdList.getId(), true);

        assertEquals(archiveResponse.statusCode(), 200,
                "Status code should be 200 when archiving list.");

        ListModel archivedList = archiveResponse.as(ListModel.class);

        assertEquals(archivedList.getId(), createdList.getId(),
                "List id should remain the same after archiving.");
        assertEquals(archivedList.getClosed(), Boolean.TRUE,
                "closed flag should be true after archiving.");

        Response getResponse = listService.getListById(createdList.getId());
        assertEquals(getResponse.statusCode(), 200,
                "GET after archiving should return 200.");
        ListModel fetched = getResponse.as(ListModel.class);
        assertEquals(fetched.getClosed(), Boolean.TRUE,
                "Fetched list should remain archived (closed=true).");
    }
}