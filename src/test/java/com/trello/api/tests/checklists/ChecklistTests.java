package com.trello.api.tests.checklists;

import com.trello.api.models.board.BoardModel;
import com.trello.api.models.card.CardModel;
import com.trello.api.models.checklist.ChecklistModel;
import com.trello.api.models.list.ListModel;
import com.trello.api.tests.base.BaseApiTest;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import static org.testng.Assert.*;

/**
 * CHECKLIST module tests – mapped from CHECKLIST sheet in Trello_API_All_TestCases_MultiSheet.xlsx.
 *
 * Tests only call services + models:
 *  - BoardService, ListService, CardService for preconditions
 *  - ChecklistService for main actions
 */
@Epic("Trello API")
@Feature("Checklist")
public class ChecklistTests extends BaseApiTest {

    // ============================================================
    // CHECKLIST_001 – Create checklist for existing card (Positive, High)
    // ============================================================
    @Test(description = "CHECKLIST_001 - Create checklist for existing card")
    @Story("CHECKLIST_001 - Create checklist for existing card")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that a checklist can be created and attached to an existing card.")
    public void CHECKLIST_001_createChecklistForExistingCard() {

        // Precondition: board + list + card
        String boardName = "API Board for CHECKLIST_001 - " + System.currentTimeMillis();
        Response boardResponse = boardService.createBoard(boardName, null);
        assertEquals(boardResponse.statusCode(), 200, "Precondition: board creation should return 200.");
        BoardModel board = boardResponse.as(BoardModel.class);
        registerBoardForCleanup(board.getId());
        assertNotNull(board.getId(), "Precondition: board id should not be null.");

        String listName = "API List for CHECKLIST_001 - " + System.currentTimeMillis();
        ListModel list = listService.createListAsModel(board.getId(), listName);
        assertNotNull(list.getId(), "Precondition: list id should not be null.");

        String cardName = "API Card for CHECKLIST_001 - " + System.currentTimeMillis();
        CardModel card = cardService.createCardAsModel(cardName, list.getId());
        assertNotNull(card.getId(), "Precondition: card id should not be null.");

        String checklistName = "API Checklist - " + System.currentTimeMillis();
        Response checklistResponse = checklistService.createChecklist(checklistName, card.getId());

        assertEquals(checklistResponse.statusCode(), 200,
                "Status code should be 200 when creating checklist for existing card.");

        ChecklistModel checklist = checklistResponse.as(ChecklistModel.class);

        assertNotNull(checklist.getId(), "Checklist id should be present.");
        assertEquals(checklist.getName(), checklistName,
                "Checklist name should match the provided value.");
        assertEquals(checklist.getIdCard(), card.getId(),
                "Checklist idCard should equal the card id.");
    }

    // ============================================================
    // CHECKLIST_002 – Create checklist with empty name (Negative, High)
    // ============================================================
    @Test(description = "CHECKLIST_002 - Create checklist with empty name")
    @Story("CHECKLIST_002 - Create checklist with empty name")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that creating a checklist with empty name returns validation error.")
    public void CHECKLIST_002_createChecklistWithEmptyNameNotAllowed() {

        // Precondition: board + list + card
        String boardName = "API Board for CHECKLIST_002 - " + System.currentTimeMillis();
        Response boardResponse = boardService.createBoard(boardName, null);
        assertEquals(boardResponse.statusCode(), 200);
        BoardModel board = boardResponse.as(BoardModel.class);
        registerBoardForCleanup(board.getId());
        assertNotNull(board.getId());

        String listName = "API List for CHECKLIST_002 - " + System.currentTimeMillis();
        ListModel list = listService.createListAsModel(board.getId(), listName);
        assertNotNull(list.getId());

        String cardName = "API Card for CHECKLIST_002 - " + System.currentTimeMillis();
        CardModel card = cardService.createCardAsModel(cardName, list.getId());
        assertNotNull(card.getId());

        Response checklistResponse = checklistService.createChecklist("", card.getId());

        int status = checklistResponse.statusCode();
        assertEquals(status, 400,
                "Expected 400 for empty checklist name (adjust if Trello uses another documented code).");

        String body = checklistResponse.getBody().asString();
        assertNotNull(body, "Error body should not be null for invalid checklist name.");

        ChecklistModel checklist = checklistResponse.as(ChecklistModel.class);
        assertNull(checklist.getId(), "No valid checklist id should be returned when name is empty.");
    }

    // ============================================================
    // CHECKLIST_003 – Create checklist for invalid card id (Negative, High)
    // ============================================================
    @Test(description = "CHECKLIST_003 - Create checklist for invalid card id")
    @Story("CHECKLIST_003 - Create checklist for invalid card id")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that creating a checklist with an invalid card id fails.")
    public void CHECKLIST_003_createChecklistForInvalidCardIdNotAllowed() {

        String invalidCardId = "invalidCard123";
        String checklistName = "Checklist Invalid Card";

        Response checklistResponse = checklistService.createChecklist(checklistName, invalidCardId);

        int status = checklistResponse.statusCode();
        assertTrue(status == 400 || status == 404,
                "Expected 400 or 404 for invalid card id, but was " + status);

        String body = checklistResponse.getBody().asString();
        assertNotNull(body, "Error body should not be null for invalid card id.");

    }

    // ============================================================
    // CHECKLIST_004 – Get checklist by valid id (Positive, High)
    // ============================================================
    @Test(description = "CHECKLIST_004 - Get checklist by valid id")
    @Story("CHECKLIST_004 - Get checklist by valid id")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that an existing checklist can be retrieved by its id.")
    public void CHECKLIST_004_getChecklistByValidId() {

        // Precondition: board + list + card + checklist
        String boardName = "API Board for CHECKLIST_004 - " + System.currentTimeMillis();
        Response boardResponse = boardService.createBoard(boardName, null);
        assertEquals(boardResponse.statusCode(), 200);
        BoardModel board = boardResponse.as(BoardModel.class);
        registerBoardForCleanup(board.getId());
        assertNotNull(board.getId());

        String listName = "API List for CHECKLIST_004 - " + System.currentTimeMillis();
        ListModel list = listService.createListAsModel(board.getId(), listName);
        assertNotNull(list.getId());

        String cardName = "API Card for CHECKLIST_004 - " + System.currentTimeMillis();
        CardModel card = cardService.createCardAsModel(cardName, list.getId());
        assertNotNull(card.getId());

        String checklistName = "Checklist CHECKLIST_004 - " + System.currentTimeMillis();
        ChecklistModel createdChecklist = checklistService.createChecklistAsModel(checklistName, card.getId());
        assertNotNull(createdChecklist.getId(), "Precondition: checklist id should not be null.");

        Response getResponse = checklistService.getChecklistById(createdChecklist.getId());

        assertEquals(getResponse.statusCode(), 200,
                "Status code should be 200 for valid checklist id.");

        ChecklistModel fetched = getResponse.as(ChecklistModel.class);

        assertEquals(fetched.getId(), createdChecklist.getId(),
                "Fetched checklist id should match the created checklist id.");
        assertEquals(fetched.getName(), checklistName,
                "Fetched name should match the original checklist name.");
        assertEquals(fetched.getIdCard(), card.getId(),
                "Fetched idCard should match the card id used during creation.");
    }

    // ============================================================
    // CHECKLIST_005 – Get checklist with invalid id (Negative, Medium)
    // ============================================================
    @Test(description = "CHECKLIST_005 - Get checklist with invalid id")
    @Story("CHECKLIST_005 - Get checklist with invalid id")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify that retrieving a checklist with invalid id returns an error.")
    public void CHECKLIST_005_getChecklistWithInvalidIdNotFound() {

        String invalidChecklistId = "invalidChecklist123";

        Response response = checklistService.getChecklistById(invalidChecklistId);

        int status = response.statusCode();
        assertTrue(status == 400 || status == 404,
                "Expected 400 or 404 for invalid checklist id, but was " + status);

        String body = response.getBody().asString();
        assertNotNull(body, "Error body should not be null for invalid checklist id.");
    }

    // ============================================================
    // CHECKLIST_006 – Update checklist name with valid id (Positive, Medium)
    // ============================================================
    @Test(description = "CHECKLIST_006 - Update checklist name with valid id")
    @Story("CHECKLIST_006 - Update checklist name with valid id")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify that an existing checklist's name can be updated when a valid id is used.")
    public void CHECKLIST_006_updateChecklistNameWithValidId() {

        // Precondition: board + list + card + checklist
        String boardName = "API Board for CHECKLIST_006 - " + System.currentTimeMillis();
        Response boardResponse = boardService.createBoard(boardName, null);
        assertEquals(boardResponse.statusCode(), 200);
        BoardModel board = boardResponse.as(BoardModel.class);
        registerBoardForCleanup(board.getId());
        assertNotNull(board.getId());

        String listName = "API List for CHECKLIST_006 - " + System.currentTimeMillis();
        ListModel list = listService.createListAsModel(board.getId(), listName);
        assertNotNull(list.getId());

        String cardName = "API Card for CHECKLIST_006 - " + System.currentTimeMillis();
        CardModel card = cardService.createCardAsModel(cardName, list.getId());
        assertNotNull(card.getId());

        String originalName = "Checklist Original CHECKLIST_006 - " + System.currentTimeMillis();
        ChecklistModel createdChecklist = checklistService.createChecklistAsModel(originalName, card.getId());
        assertNotNull(createdChecklist.getId(), "Precondition: checklist id should not be null.");

        String newName = "Checklist Updated CHECKLIST_006 - " + System.currentTimeMillis();
        Response updateResponse = checklistService.updateChecklistName(createdChecklist.getId(), newName);

        assertEquals(updateResponse.statusCode(), 200,
                "Status code should be 200 for valid checklist update.");

        ChecklistModel updated = updateResponse.as(ChecklistModel.class);

        assertEquals(updated.getId(), createdChecklist.getId(),
                "Checklist id should remain the same after update.");
        assertEquals(updated.getName(), newName,
                "Checklist name should be updated to the new value.");

        Response getResponse = checklistService.getChecklistById(createdChecklist.getId());
        assertEquals(getResponse.statusCode(), 200);
        ChecklistModel fetched = getResponse.as(ChecklistModel.class);

        assertEquals(fetched.getName(), newName,
                "Fetched checklist name after update should match the new name.");
        assertEquals(fetched.getIdCard(), card.getId(),
                "Checklist should still be linked to the same card.");
    }

    // ============================================================
    // CHECKLIST_007 – Delete checklist with valid id (Positive, High)
    // ============================================================
    @Test(description = "CHECKLIST_007 - Delete checklist with valid id")
    @Story("CHECKLIST_007 - Delete checklist with valid id")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that a checklist can be deleted successfully when a valid id is provided.")
    public void CHECKLIST_007_deleteChecklistWithValidId() {

        // Precondition: board + list + card + checklist
        String boardName = "API Board for CHECKLIST_007 - " + System.currentTimeMillis();
        Response boardResponse = boardService.createBoard(boardName, null);
        assertEquals(boardResponse.statusCode(), 200);
        BoardModel board = boardResponse.as(BoardModel.class);
        registerBoardForCleanup(board.getId());
        assertNotNull(board.getId());

        String listName = "API List for CHECKLIST_007 - " + System.currentTimeMillis();
        ListModel list = listService.createListAsModel(board.getId(), listName);
        assertNotNull(list.getId());

        String cardName = "API Card for CHECKLIST_007 - " + System.currentTimeMillis();
        CardModel card = cardService.createCardAsModel(cardName, list.getId());
        assertNotNull(card.getId());

        String checklistName = "Checklist To Delete CHECKLIST_007 - " + System.currentTimeMillis();
        ChecklistModel checklist = checklistService.createChecklistAsModel(checklistName, card.getId());
        assertNotNull(checklist.getId(), "Precondition: checklist id should not be null.");

        Response deleteResponse = checklistService.deleteChecklist(checklist.getId());

        int deleteStatus = deleteResponse.statusCode();
        // Excel: 200 or documented success code (200/204 are common)
        assertTrue(deleteStatus == 200 || deleteStatus == 204,
                "Expected 200 or 204 when deleting existing checklist, but was " + deleteStatus);

        Response getResponse = checklistService.getChecklistById(checklist.getId());
        int getStatus = getResponse.statusCode();

        assertTrue(getStatus == 400 || getStatus == 404,
                "After delete, expected 400 or 404 when fetching checklist, but was " + getStatus);
    }

    // ============================================================
    // CHECKLIST_008 – Delete checklist with invalid id (Negative, Medium)
    // ============================================================
    @Test(description = "CHECKLIST_008 - Delete checklist with invalid id")
    @Story("CHECKLIST_008 - Delete checklist with invalid id")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify that deleting a checklist with invalid id returns an error.")
    public void CHECKLIST_008_deleteChecklistWithInvalidIdNotAllowed() {

        String invalidChecklistId = "invalidChecklist123";

        Response response = checklistService.deleteChecklist(invalidChecklistId);

        int status = response.statusCode();
        assertTrue(status == 400 || status == 404,
                "Expected 400 or 404 when deleting checklist with invalid id, but was " + status);

        String body = response.getBody().asString();
        assertNotNull(body, "Error body should not be null for invalid checklist delete.");
    }
}