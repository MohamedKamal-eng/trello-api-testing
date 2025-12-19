package com.trello.api.tests.cards;

import com.trello.api.models.board.BoardModel;
import com.trello.api.models.card.CardModel;
import com.trello.api.models.list.ListModel;
import com.trello.api.tests.base.BaseApiTest;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import static org.testng.Assert.*;

/**
 * CARD module tests – mapped from CARD sheet in Trello_API_All_TestCases_MultiSheet.xlsx.
 *
 * Tests ONLY call services + models (BoardService, ListService, CardService).
 */
@Epic("Trello API")
@Feature("Card")
public class CardTests extends BaseApiTest {

    // ============================================================
    // CARD_001 – Create card with minimal required fields (Positive, High)
    // ============================================================
    @Test(description = "CARD_001 - Create card with minimal required fields")
    @Story("CARD_001 - Create card with minimal required fields")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that a card can be created when only required fields (name, idList) are provided.")
    public void CARD_001_createCardWithMinimalRequiredFields() {

        // Precondition: existing board + list
        String boardName = "API Board for CARD_001 - " + System.currentTimeMillis();
        Response boardResponse = boardService.createBoard(boardName, null);
        assertEquals(boardResponse.statusCode(), 200, "Precondition: board creation should return 200.");
        BoardModel board = boardResponse.as(BoardModel.class);
        registerBoardForCleanup(board.getId());
        assertNotNull(board.getId(), "Precondition: board id should not be null.");

        String listName = "API List for CARD_001 - " + System.currentTimeMillis();
        ListModel list = listService.createListAsModel(board.getId(), listName);
        assertNotNull(list.getId(), "Precondition: list id should not be null.");

        String cardName = "API Card - " + System.currentTimeMillis();
        Response cardResponse = cardService.createCard(cardName, list.getId());

        assertEquals(cardResponse.statusCode(), 200,
                "Status code should be 200 for card creation with minimal required fields.");

        CardModel card = cardResponse.as(CardModel.class);

        assertNotNull(card.getId(), "Card id should be present.");
        assertEquals(card.getName(), cardName, "Card name should match the provided value.");
        assertEquals(card.getIdList(), list.getId(), "idList should match the list id used in the request.");
    }

    // ============================================================
    // CARD_002 – Create card with full details (Positive, Medium)
    // ============================================================
    @Test(description = "CARD_002 - Create card with full details")
    @Story("CARD_002 - Create card with full details")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify that a card can be created with optional fields like desc and pos.")
    public void CARD_002_createCardWithFullDetails() {

        // Precondition: existing board + list
        String boardName = "API Board for CARD_002 - " + System.currentTimeMillis();
        Response boardResponse = boardService.createBoard(boardName, null);
        assertEquals(boardResponse.statusCode(), 200, "Precondition: board creation should return 200.");
        BoardModel board = boardResponse.as(BoardModel.class);
        registerBoardForCleanup(board.getId());
        assertNotNull(board.getId(), "Precondition: board id should not be null.");

        String listName = "API List for CARD_002 - " + System.currentTimeMillis();
        ListModel list = listService.createListAsModel(board.getId(), listName);
        assertNotNull(list.getId(), "Precondition: list id should not be null.");

        String cardName = "API Card Full";
        String desc = "Card created for testing";
        String pos = "top";

        Response cardResponse = cardService.createCardWithDetails(cardName, list.getId(), desc, pos);

        assertEquals(cardResponse.statusCode(), 200,
                "Status code should be 200 for card creation with full details.");

        CardModel card = cardResponse.as(CardModel.class);

        assertNotNull(card.getId(), "Card id should be present.");
        assertEquals(card.getName(), cardName, "Card name should match input.");
        assertEquals(card.getIdList(), list.getId(), "idList should match the target list id.");
    }

    // ============================================================
    // CARD_003 – Create card with invalid list id (Negative, High)
    // ============================================================
    @Test(description = "CARD_003 - Create card with invalid list id")
    @Story("CARD_003 - Create card with invalid list id")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that creating a card with an invalid list id fails.")
    public void CARD_003_createCardWithInvalidListIdNotAllowed() {

        String invalidListId = "invalidList12345";
        String cardName = "Invalid List Card";

        Response response = cardService.createCard(cardName, invalidListId);

        int status = response.statusCode();
        assertTrue(status == 400 || status == 404,
                "Expected 400 or 404 for invalid list id, but was " + status);

        String contentType = response.getContentType();
        String body = response.getBody().asString();

        assertNotNull(body, "Error body should not be null for invalid list id.");
        assertNotNull(contentType, "Content-Type should be present for invalid list id response.");

        String bodyLower = body.toLowerCase();
        assertTrue(bodyLower.contains("invalid") && bodyLower.contains("idlist"),
                "Error message should mention invalid idList, but was: " + body);
    }

    // ============================================================
    // CARD_004 – Create card without authentication (Negative, High)
    // ============================================================
    @Test(description = "CARD_004 - Create card without authentication")
    @Story("CARD_004 - Create card without authentication")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that creating a card without authentication (no key/token) is rejected.")
    public void CARD_004_createCardWithoutAuthenticationNotAllowed() {

        // Precondition: existing board + list (list id is valid, only auth is missing)
        String boardName = "API Board for CARD_004 - " + System.currentTimeMillis();
        Response boardResponse = boardService.createBoard(boardName, null);
        assertEquals(boardResponse.statusCode(), 200, "Precondition: board creation should return 200.");
        BoardModel board = boardResponse.as(BoardModel.class);
        registerBoardForCleanup(board.getId());
        assertNotNull(board.getId(), "Precondition: board id should not be null.");

        String listName = "API List for CARD_004 - " + System.currentTimeMillis();
        ListModel list = listService.createListAsModel(board.getId(), listName);
        assertNotNull(list.getId(), "Precondition: list id should not be null.");

        String cardName = "Card No Auth";

        Response response = cardService.createCardWithoutAuth(cardName, list.getId());

        int status = response.statusCode();
        assertTrue(status == 401 || status == 403,
                "Expected 401 or 403 for unauthenticated request, but was " + status);

        String body = response.getBody().asString();
        assertNotNull(body, "Error body should not be null for unauthorized request.");
    }

    // ============================================================
    // CARD_005 – Create card without list id (Negative, High)
    // ============================================================
    @Test(description = "CARD_005 - Create card without list id")
    @Story("CARD_005 - Create card without list id")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that creating a card without the required idList fails.")
    public void CARD_005_createCardWithoutListIdNotAllowed() {

        String cardName = "Card Missing List";

        Response response = cardService.createCardWithoutListId(cardName);

        int status = response.statusCode();
        assertEquals(status, 400,
                "Expected 400 or validation error when idList is missing. " +
                        "Adjust if Trello uses a different documented code.");

        String contentType = response.getContentType();
        String body = response.getBody().asString();

        assertNotNull(body, "Error body should not be null when idList is missing.");
        assertNotNull(contentType, "Content-Type should be present when idList is missing.");

        String bodyLower = body.toLowerCase();
        assertTrue(bodyLower.contains("idlist"),
                "Error message should mention missing idList, but was: " + body);
    }

    // ============================================================
    // CARD_006 – Get card by valid id (Positive, High)
    // ============================================================
    @Test(description = "CARD_006 - Get card by valid id")
    @Story("CARD_006 - Get card by valid id")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that an existing card can be retrieved by its valid id.")
    public void CARD_006_getCardByValidId() {

        // Precondition: board + list + card
        String boardName = "API Board for CARD_006 - " + System.currentTimeMillis();
        Response boardResponse = boardService.createBoard(boardName, null);
        assertEquals(boardResponse.statusCode(), 200);
        BoardModel board = boardResponse.as(BoardModel.class);
        registerBoardForCleanup(board.getId());
        assertNotNull(board.getId());

        String listName = "API List for CARD_006 - " + System.currentTimeMillis();
        ListModel list = listService.createListAsModel(board.getId(), listName);
        assertNotNull(list.getId());

        String cardName = "API Card CARD_006 - " + System.currentTimeMillis();
        CardModel createdCard = cardService.createCardAsModel(cardName, list.getId());
        assertNotNull(createdCard.getId(), "Precondition: card id should not be null.");

        Response getResponse = cardService.getCardById(createdCard.getId());

        assertEquals(getResponse.statusCode(), 200,
                "Status code should be 200 for valid card id.");

        CardModel fetched = getResponse.as(CardModel.class);

        assertEquals(fetched.getId(), createdCard.getId(),
                "Fetched card id should match the created card id.");
        assertEquals(fetched.getName(), cardName,
                "Fetched card name should match the original name.");
        assertEquals(fetched.getIdList(), list.getId(),
                "Fetched idList should match the list where card was created.");
    }

    // ============================================================
    // CARD_007 – Get card with invalid id (Negative, Medium)
    // ============================================================
    @Test(description = "CARD_007 - Get card with invalid id")
    @Story("CARD_007 - Get card with invalid id")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify that retrieving a card with invalid/non-existing id returns an error.")
    public void CARD_007_getCardWithInvalidIdNotFound() {

        String invalidCardId = "invalidCard12345";

        Response response = cardService.getCardById(invalidCardId);

        int status = response.statusCode();
        assertTrue(status == 400 || status == 404,
                "Expected 400 or 404 for invalid card id, but was " + status);

        String body = response.getBody().asString();
        assertNotNull(body, "Error body should not be null for invalid card id.");
    }

    // ============================================================
    // CARD_008 – Update card name with valid id (Positive, High)
    // ============================================================
    @Test(description = "CARD_008 - Update card name with valid id")
    @Story("CARD_008 - Update card name with valid id")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that an existing card's name can be updated using a valid id.")
    public void CARD_008_updateCardNameWithValidId() {

        // Precondition: board + list + card
        String boardName = "API Board for CARD_008 - " + System.currentTimeMillis();
        Response boardResponse = boardService.createBoard(boardName, null);
        assertEquals(boardResponse.statusCode(), 200);
        BoardModel board = boardResponse.as(BoardModel.class);
        registerBoardForCleanup(board.getId());
        assertNotNull(board.getId());

        String listName = "API List for CARD_008 - " + System.currentTimeMillis();
        ListModel list = listService.createListAsModel(board.getId(), listName);
        assertNotNull(list.getId());

        String originalName = "API Card Original CARD_008 - " + System.currentTimeMillis();
        CardModel createdCard = cardService.createCardAsModel(originalName, list.getId());
        assertNotNull(createdCard.getId());

        String newName = "API Card Updated CARD_008 - " + System.currentTimeMillis();
        Response updateResponse = cardService.updateCardName(createdCard.getId(), newName);

        assertEquals(updateResponse.statusCode(), 200,
                "Status code should be 200 for valid card update.");

        CardModel updated = updateResponse.as(CardModel.class);

        assertEquals(updated.getId(), createdCard.getId(),
                "Card id should remain the same after update.");
        assertEquals(updated.getName(), newName,
                "Card name should be updated to the new value.");

        Response getResponse = cardService.getCardById(createdCard.getId());
        assertEquals(getResponse.statusCode(), 200);
        CardModel fetched = getResponse.as(CardModel.class);
        assertEquals(fetched.getName(), newName,
                "Fetched card name after update should match the new name.");
    }

    // ============================================================
    // CARD_009 – Move card to another list (Positive, Medium)
    // ============================================================
    @Test(description = "CARD_009 - Move card to another list")
    @Story("CARD_009 - Move card to another list")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify that a card can be moved from one list to another list on the same board.")
    public void CARD_009_moveCardToAnotherList() {

        // Precondition: board + source list + target list + card on source list
        String boardName = "API Board for CARD_009 - " + System.currentTimeMillis();
        Response boardResponse = boardService.createBoard(boardName, null);
        assertEquals(boardResponse.statusCode(), 200);
        BoardModel board = boardResponse.as(BoardModel.class);
        registerBoardForCleanup(board.getId());
        assertNotNull(board.getId());

        ListModel sourceList = listService.createListAsModel(board.getId(),
                "Source List CARD_009 - " + System.currentTimeMillis());
        assertNotNull(sourceList.getId());

        ListModel targetList = listService.createListAsModel(board.getId(),
                "Target List CARD_009 - " + System.currentTimeMillis());
        assertNotNull(targetList.getId());

        CardModel card = cardService.createCardAsModel("Card To Move CARD_009 - " + System.currentTimeMillis(),
                sourceList.getId());
        assertNotNull(card.getId());
        assertEquals(card.getIdList(), sourceList.getId(),
                "Precondition: card should start in source list.");

        Response moveResponse = cardService.moveCardToList(card.getId(), targetList.getId());

        assertEquals(moveResponse.statusCode(), 200,
                "Status code should be 200 when moving card to another list.");

        CardModel moved = moveResponse.as(CardModel.class);

        assertEquals(moved.getId(), card.getId(), "Card id should remain the same after move.");
        assertEquals(moved.getIdList(), targetList.getId(),
                "idList should match the target list id.");

        Response getResponse = cardService.getCardById(card.getId());
        assertEquals(getResponse.statusCode(), 200);
        CardModel fetched = getResponse.as(CardModel.class);
        assertEquals(fetched.getIdList(), targetList.getId(),
                "After move, GET should show card attached to target list.");
    }

    // ============================================================
    // CARD_010 – Update card with invalid id (Negative, Medium)
    // ============================================================
    @Test(description = "CARD_010 - Update card with invalid id")
    @Story("CARD_010 - Update card with invalid id")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify that updating a card with invalid/non-existing id returns an error.")
    public void CARD_010_updateCardWithInvalidIdNotAllowed() {

        String invalidCardId = "invalidCard12345";

        Response response = cardService.updateCardName(invalidCardId, "Any Name");

        int status = response.statusCode();
        assertTrue(status == 400 || status == 404,
                "Expected 400 or 404 when updating card with invalid id, but was " + status);

        String body = response.getBody().asString();
        assertNotNull(body, "Error body should not be null for invalid card update.");
    }

    // ============================================================
    // CARD_011 – Delete card with valid id (Positive, High)
    // ============================================================
    @Test(description = "CARD_011 - Delete card with valid id")
    @Story("CARD_011 - Delete card with valid id")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that a card can be deleted successfully when a valid id is provided.")
    public void CARD_011_deleteCardWithValidId() {

        // Precondition: board + list + card
        String boardName = "API Board for CARD_011 - " + System.currentTimeMillis();
        Response boardResponse = boardService.createBoard(boardName, null);
        assertEquals(boardResponse.statusCode(), 200);
        BoardModel board = boardResponse.as(BoardModel.class);
        registerBoardForCleanup(board.getId());
        assertNotNull(board.getId());

        String listName = "API List for CARD_011 - " + System.currentTimeMillis();
        ListModel list = listService.createListAsModel(board.getId(), listName);
        assertNotNull(list.getId());

        CardModel card = cardService.createCardAsModel("Card To Delete CARD_011 - " + System.currentTimeMillis(),
                list.getId());
        assertNotNull(card.getId(), "Precondition: card id should not be null.");

        Response deleteResponse = cardService.deleteCard(card.getId());

        int deleteStatus = deleteResponse.statusCode();
        assertTrue(deleteStatus == 200 || deleteStatus == 204,
                "Expected 200 or 204 when deleting existing card, but was " + deleteStatus);

        Response getResponse = cardService.getCardById(card.getId());
        int getStatus = getResponse.statusCode();

        assertTrue(getStatus == 400 || getStatus == 404,
                "After delete, expected 400 or 404 when fetching card, but was " + getStatus);
    }

    // ============================================================
    // CARD_012 – Delete card with invalid id (Negative, Medium)
    // ============================================================
    @Test(description = "CARD_012 - Delete card with invalid id")
    @Story("CARD_012 - Delete card with invalid id")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify that deleting a card with invalid/non-existing id returns an error.")
    public void CARD_012_deleteCardWithInvalidIdNotAllowed() {

        String invalidCardId = "invalidCard12345";

        Response response = cardService.deleteCard(invalidCardId);

        int status = response.statusCode();
        assertTrue(status == 400 || status == 404,
                "Expected 400 or 404 when deleting card with invalid id, but was " + status);

        String body = response.getBody().asString();
        assertNotNull(body, "Error body should not be null for invalid card delete.");
    }

    // ============================================================
    // CARD_013 – Create card with very long name near max length (Edge, Medium)
    // ============================================================
    @Test(description = "CARD_013 - Create card with very long name near max length")
    @Story("CARD_013 - Create card with very long name near max length")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify behavior when creating a card with a name close to the maximum allowed length.")
    public void CARD_013_createCardWithVeryLongName() {

        // Precondition: board + list
        String boardName = "API Board for CARD_013 - " + System.currentTimeMillis();
        Response boardResponse = boardService.createBoard(boardName, null);
        assertEquals(boardResponse.statusCode(), 200);
        BoardModel board = boardResponse.as(BoardModel.class);
        registerBoardForCleanup(board.getId());
        assertNotNull(board.getId());

        String listName = "API List for CARD_013 - " + System.currentTimeMillis();
        ListModel list = listService.createListAsModel(board.getId(), listName);
        assertNotNull(list.getId());

        StringBuilder sb = new StringBuilder("LongCardName_");
        while (sb.length() < 150) { // adjust length if you want
            sb.append("X");
        }
        String longName = sb.toString();

        Response response = cardService.createCard(longName, list.getId());

        int status = response.statusCode();
        assertTrue(status == 200 || status == 400,
                "Expected 200 or 400 for long card name, but was " + status);

        if (status == 200) {
            CardModel card = response.as(CardModel.class);
            assertNotNull(card.getId(), "Card id should be present when creation succeeds.");
            assertNotNull(card.getName(), "Card name should be present.");
        }
    }

    // ============================================================
    // CARD_014 – Update card with unsupported/invalid field parameter (Negative, Low)
    // ============================================================
    @Test(description = "CARD_014 - Update card with unsupported/invalid field parameter")
    @Story("CARD_014 - Update card with unsupported/invalid field parameter")
    @Severity(SeverityLevel.MINOR)
    @Description("Verify behavior when updating a card with an unsupported or invalid field parameter.")
    public void CARD_014_updateCardWithUnsupportedFieldParameter() {

        // Precondition: board + list + card
        String boardName = "API Board for CARD_014 - " + System.currentTimeMillis();
        Response boardResponse = boardService.createBoard(boardName, null);
        assertEquals(boardResponse.statusCode(), 200);
        BoardModel board = boardResponse.as(BoardModel.class);
        registerBoardForCleanup(board.getId());
        assertNotNull(board.getId());

        String listName = "API List for CARD_014 - " + System.currentTimeMillis();
        ListModel list = listService.createListAsModel(board.getId(), listName);
        assertNotNull(list.getId());

        CardModel card = cardService.createCardAsModel("Card For Unsupported Field", list.getId());
        assertNotNull(card.getId());

        Response updateResponse = cardService.updateCardWithUnsupportedField(card.getId(), "unknownParam", "value");

        int status = updateResponse.statusCode();
        assertTrue(status == 200 || status == 400,
                "Expected 200 (ignored) or 400 (validation error) for unsupported field, but was " + status);

        Response getResponse = cardService.getCardById(card.getId());
        int getStatus = getResponse.statusCode();

        assertEquals(getStatus, 200,
                "Card should still be retrievable after unsupported field update (if not deleted).");

        CardModel fetched = getResponse.as(CardModel.class);
        assertNotNull(fetched.getId(), "Fetched card id should not be null.");
        assertEquals(fetched.getId(), card.getId(), "Fetched card id should match original card.");
        assertEquals(fetched.getIdList(), list.getId(), "Fetched card should still belong to the same list.");
    }
}