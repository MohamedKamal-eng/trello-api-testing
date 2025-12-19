package com.trello.api.tests.e2e;

import com.trello.api.models.board.BoardModel;
import com.trello.api.models.card.CardModel;
import com.trello.api.models.checklist.ChecklistModel;
import com.trello.api.models.label.LabelModel;
import com.trello.api.models.list.ListModel;
import com.trello.api.models.organization.OrganizationModel;
import com.trello.api.models.webhook.WebhookModel;
import com.trello.api.tests.base.BaseApiTest;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import java.util.List;

import static org.testng.Assert.*;

/**
 * E2E test scenarios combining multiple Trello modules.
 * Mapped directly from the E2E sheet in Trello_API_All_TestCases_MultiSheet.xlsx
 * (E2E_001 → E2E_007).
 */
@Epic("Trello API")
@Feature("End-to-End Scenarios")
public class E2ETests extends BaseApiTest {

    // ============================================================
    // E2E_001 – Board → List → Card basic lifecycle  (High)
    // ============================================================
    @Test(description = "E2E_001 - Board → List → Card basic lifecycle")
    @Story("E2E_001 - Board → List → Card basic lifecycle")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify core lifecycle: create board, list, card then clean up by deleting card and board.")
    public void E2E_001_boardListCardBasicLifecycle() {

        // 1. Create board
        String boardName = "E2E_001 Board - " + System.currentTimeMillis();
        Response boardResp = boardService.createBoard(boardName, null);
        assertEquals(boardResp.statusCode(), 200);
        BoardModel board = boardResp.as(BoardModel.class);
        registerBoardForCleanup(board.getId());
        assertNotNull(board.getId());

        // 2. Create list
        String listName = "E2E_001 List - " + System.currentTimeMillis();
        ListModel list = listService.createListAsModel(board.getId(), listName);
        assertNotNull(list.getId());

        // 3. Create card
        String cardName = "E2E_001 Card - " + System.currentTimeMillis();
        CardModel card = cardService.createCardAsModel(cardName, list.getId());
        assertNotNull(card.getId());

        // 4. Verify card is returned by GET /cards/{id}
        Response getCardResp = cardService.getCardById(card.getId());
        assertEquals(getCardResp.statusCode(), 200);
        CardModel fetchedCard = getCardResp.as(CardModel.class);
        assertEquals(fetchedCard.getId(), card.getId());
        assertEquals(fetchedCard.getName(), cardName);

    }

    // ============================================================
    // E2E_002 – Board → List → Card → Checklist → Comment then cleanup (High)
    // ============================================================
    @Test(description = "E2E_002 - Board → List → Card → Checklist → Comment then cleanup")
    @Story("E2E_002 - Board → List → Card → Checklist → Comment then cleanup")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify card with checklist and comment, then cleanup checklist, card and board.")
    public void E2E_002_boardListCardChecklistCommentCleanup() {

        // Board + list + card
        String boardName = "E2E_002 Board - " + System.currentTimeMillis();
        Response boardResp = boardService.createBoard(boardName, null);
        assertEquals(boardResp.statusCode(), 200);
        BoardModel board = boardResp.as(BoardModel.class);
        registerBoardForCleanup(board.getId());
        assertNotNull(board.getId());

        String listName = "E2E_002 List - " + System.currentTimeMillis();
        ListModel list = listService.createListAsModel(board.getId(), listName);
        assertNotNull(list.getId());

        String cardName = "E2E_002 Card - " + System.currentTimeMillis();
        CardModel card = cardService.createCardAsModel(cardName, list.getId());
        assertNotNull(card.getId());

        String checklistName = "E2E_002 Checklist - " + System.currentTimeMillis();
        ChecklistModel checklist = checklistService.createChecklistAsModel(checklistName,card.getId());
        assertNotNull(checklist.getId());
        assertEquals(checklist.getIdCard(), card.getId());

        String commentText = "E2E_002 comment on card";
        Response commentResp = commentService.addCommentToCard(card.getId(), commentText);
        assertEquals(commentResp.statusCode(), 200);
        String commentActionId = commentResp.jsonPath().getString("id");
        assertNotNull(commentActionId);
        assertEquals(commentResp.jsonPath().getString("data.card.id"), card.getId());
        assertEquals(commentResp.jsonPath().getString("data.text"), commentText);


    }

    // ============================================================
    // E2E_003 – Organization → Board → Card then cleanup all (Medium)
    // ============================================================
    @Test(description = "E2E_003 - Organization → Board → Card then cleanup all")
    @Story("E2E_003 - Organization → Board → Card then cleanup all")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify org → board → list → card flow and then cleanup card, board and organization.")
    public void E2E_003_organizationBoardCardCleanupAll() {

        // 1. Create organization
        String orgName = "e2e-org-" + System.currentTimeMillis();
        String orgDisplayName = "E2E_003 Org";
        OrganizationModel org =
                organizationService.createOrganizationAsModel(orgName, orgDisplayName);
        assertNotNull(org.getId());

        // 2. Create board associated to organization
        String boardName = "E2E_003 Board - " + System.currentTimeMillis();
        Response boardResp = boardService.createBoard(boardName, org.getId());
        assertEquals(boardResp.statusCode(), 200);
        BoardModel board = boardResp.as(BoardModel.class);
        registerBoardForCleanup(board.getId());
        assertNotNull(board.getId());
        assertEquals(board.getIdOrganization(), org.getId());

        // 3. Create list and card on that board
        String listName = "E2E_003 List - " + System.currentTimeMillis();
        ListModel list = listService.createListAsModel(board.getId(), listName);
        assertNotNull(list.getId());

        String cardName = "E2E_003 Card - " + System.currentTimeMillis();
        CardModel card = cardService.createCardAsModel(cardName, list.getId());
        assertNotNull(card.getId());

        Response getCardResp = cardService.getCardById(card.getId());
        assertEquals(getCardResp.statusCode(), 200);
        CardModel fetchedCard = getCardResp.as(CardModel.class);
        assertEquals(fetchedCard.getId(), card.getId());

    }

    // ============================================================
    // E2E_004 – Board → List → Card → Label → Search card by label (Medium)
    // ============================================================
    @Test(description = "E2E_004 - Board → List → Card → Label → Search card by label")
    @Story("E2E_004 - Board → List → Card → Label → Search card by label")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify that cards with a specific label on a board can be found via search filtered by board and label.")
    public void E2E_004_boardListCardLabelSearchByLabel() throws InterruptedException {

        // Board + list + card
        String boardName = "E2E_004 Board - " + System.currentTimeMillis();
        Response boardResp = boardService.createBoard(boardName, null);
        assertEquals(boardResp.statusCode(), 200);
        BoardModel board = boardResp.as(BoardModel.class);
        registerBoardForCleanup(board.getId());
        assertNotNull(board.getId());

        String listName = "E2E_004 List - " + System.currentTimeMillis();
        ListModel list = listService.createListAsModel(board.getId(), listName);
        assertNotNull(list.getId());

        String cardName = "E2E_004 Card - " + System.currentTimeMillis();
        CardModel card = cardService.createCardAsModel(cardName, list.getId());
        assertNotNull(card.getId());

        String labelName = "E2E_004 Label - " + System.currentTimeMillis();
        LabelModel label = labelService.createLabelAsModel(labelName, "green", board.getId());
        assertNotNull(label.getId());

        Response attachResp = cardLabelService.addExistingLabelToCard(card.getId(), label.getId());
        int attachStatus = attachResp.statusCode();
        assertTrue(attachStatus == 200 || attachStatus == 201,
                "Expected 200 or 201 when attaching label to card, but was " + attachStatus);

        boolean found = false;
        String lastBody = null;
        int maxAttempts = 30;
        int sleepMillis = 2000;

        for (int attempt = 1; attempt <= maxAttempts && !found; attempt++) {

            Response searchResp = searchService.searchAuthenticated(
                    cardName,
                    "cards",
                    null,
                    null,
                    board.getId(),
                    label.getId()
            );

            assertEquals(searchResp.statusCode(), 200,
                    "Status code should be 200 for filtered search.");

            lastBody = searchResp.asString();
            System.out.println(">>> [E2E_004] Attempt " + attempt + " search body: " + lastBody);

            List<String> resultCardIds    = searchResp.jsonPath().getList("cards.id");
            List<String> resultCardBoards = searchResp.jsonPath().getList("cards.idBoard");
            List<List<String>> resultCardLabelIds = searchResp.jsonPath().getList("cards.idLabels");

            assertNotNull(resultCardIds, "cards.id list should not be null.");
            assertNotNull(resultCardBoards, "cards.idBoard list should not be null.");
            assertNotNull(resultCardLabelIds, "cards.idLabels list should not be null.");

            if (resultCardIds.contains(card.getId())) {
                found = true;

                for (int i = 0; i < resultCardIds.size(); i++) {
                    assertEquals(resultCardBoards.get(i), board.getId(),
                            "Each returned card should belong to the created board.");

                    List<String> labelsForCard = resultCardLabelIds.get(i);
                    assertNotNull(labelsForCard, "Each card's idLabels should not be null.");
                    assertTrue(labelsForCard.contains(label.getId()),
                            "Each returned card should contain the specified label.");
                }
                break;
            }

            Thread.sleep(sleepMillis);
        }

        assertTrue(found,
                "Search result should contain the card we created within the retry window. "
                        + "Last body: " + lastBody);
    }

    // ============================================================
    // E2E_005 – Card lifecycle with checklist and comments then cleanup (Medium)
    // ============================================================
    @Test(description = "E2E_005 - Card lifecycle with checklist and comments then cleanup")
    @Story("E2E_005 - Card lifecycle with checklist and comments then cleanup")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify card lifecycle including checklist and multiple comments, then cleanup all data.")
    public void E2E_005_cardLifecycleWithChecklistAndCommentsCleanup() {

        String boardName = "E2E_005 Board - " + System.currentTimeMillis();
        Response boardResp = boardService.createBoard(boardName, null);
        assertEquals(boardResp.statusCode(), 200);
        BoardModel board = boardResp.as(BoardModel.class);
        registerBoardForCleanup(board.getId());
        assertNotNull(board.getId());

        String listName = "E2E_005 List - " + System.currentTimeMillis();
        ListModel list = listService.createListAsModel(board.getId(), listName);
        assertNotNull(list.getId());

        String cardName = "E2E_005 Card - " + System.currentTimeMillis();
        CardModel card = cardService.createCardAsModel(cardName, list.getId());
        assertNotNull(card.getId());

        // Create checklist for card
        String checklistName = "E2E_005 Checklist - " + System.currentTimeMillis();
        ChecklistModel checklist = checklistService.createChecklistAsModel(checklistName, card.getId());
        assertNotNull(checklist.getId());
        assertEquals(checklist.getIdCard(), card.getId());

        String comment1 = "E2E_005 comment 1";
        String comment2 = "E2E_005 comment 2";
        Response commentResp1 = commentService.addCommentToCard(card.getId(), comment1);
        Response commentResp2 = commentService.addCommentToCard(card.getId(), comment2);

        assertEquals(commentResp1.statusCode(), 200);
        assertEquals(commentResp2.statusCode(), 200);

        assertEquals(commentResp1.jsonPath().getString("data.card.id"), card.getId());
        assertEquals(commentResp2.jsonPath().getString("data.card.id"), card.getId());

    }

    // ============================================================
    // E2E_006 – Board with multiple lists and cards, validate search with limits (Medium)
    // ============================================================
    @Test(description = "E2E_006 - Board with multiple lists and cards, validate search with limits")
    @Story("E2E_006 - Board with multiple lists and cards, validate search with limits")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify search respects limit when there are multiple cards across lists on the same board.")
    public void E2E_006_boardWithMultipleListsAndCardsValidateSearchLimits() {

        // 1. Create board
        String boardName = "E2E_006 Board - " + System.currentTimeMillis();
        Response boardResp = boardService.createBoard(boardName, null);
        assertEquals(boardResp.statusCode(), 200);
        BoardModel board = boardResp.as(BoardModel.class);
        registerBoardForCleanup(board.getId());
        assertNotNull(board.getId());

        // 2. Create multiple lists and cards with common keyword
        String keyword = "E2E006Keyword";
        ListModel list1 = listService.createListAsModel(board.getId(), "E2E_006 List1 - " + System.currentTimeMillis());
        ListModel list2 = listService.createListAsModel(board.getId(), "E2E_006 List2 - " + System.currentTimeMillis());
        assertNotNull(list1.getId());
        assertNotNull(list2.getId());

        CardModel card1 = cardService.createCardAsModel(keyword + " Card1 - " + System.currentTimeMillis(), list1.getId());
        CardModel card2 = cardService.createCardAsModel(keyword + " Card2 - " + System.currentTimeMillis(), list2.getId());
        CardModel card3 = cardService.createCardAsModel(keyword + " Card3 - " + System.currentTimeMillis(), list2.getId());

        assertNotNull(card1.getId());
        assertNotNull(card2.getId());
        assertNotNull(card3.getId());

        // 3. Call search with keyword and limit < total cards
        int limit = 2;
        Response searchResp = searchService.searchAuthenticated(
                keyword,
                "cards",
                limit,
                null,
                board.getId(),
                null
        );
        assertEquals(searchResp.statusCode(), 200);

        List<String> resultCardIds = searchResp.jsonPath().getList("cards.id");
        List<String> resultCardBoards = searchResp.jsonPath().getList("cards.idBoard");
        List<String> resultCardNames = searchResp.jsonPath().getList("cards.name");

        assertNotNull(resultCardIds);
        assertNotNull(resultCardBoards);
        assertNotNull(resultCardNames);

        assertTrue(resultCardIds.size() <= limit,
                "Number of results should not exceed the specified limit.");

        for (int i = 0; i < resultCardIds.size(); i++) {
            assertEquals(resultCardBoards.get(i), board.getId(),
                    "Each card should belong to the created board.");
            assertTrue(resultCardNames.get(i).contains(keyword),
                    "Each card name should contain the keyword.");
        }

    }

    // ============================================================
    // E2E_007 – Create webhook for board and verify after board changes (Medium)
    // ============================================================
    @Test(description = "E2E_007 - Create webhook for board and verify after board changes")
    @Story("E2E_007 - Create webhook for board and verify after board changes")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify webhook remains active after performing actions on the board, then cleanup.")
    public void E2E_007_createWebhookForBoardAndVerifyAfterBoardChanges() {

        // 1. Create board
        String boardName = "E2E_007 Board - " + System.currentTimeMillis();
        Response boardResp = boardService.createBoard(boardName, null);
        assertEquals(boardResp.statusCode(), 200);
        BoardModel board = boardResp.as(BoardModel.class);
        registerBoardForCleanup(board.getId());
        assertNotNull(board.getId());

        // 2. Create webhook for board
        String callbackUrl = webhookService.buildCallbackUrl();
        WebhookModel webhook =
                webhookService.createWebhookAsModel(callbackUrl, board.getId(), true);
        assertNotNull(webhook.getId());
        assertEquals(webhook.getIdModel(), board.getId());
        assertEquals(webhook.getCallbackURL(), callbackUrl);
        assertEquals(webhook.getActive(), Boolean.TRUE);

        // 3. Perform an action on board (create a card)
        String listName = "E2E_007 List - " + System.currentTimeMillis();
        ListModel list = listService.createListAsModel(board.getId(), listName);
        assertNotNull(list.getId());

        String cardName = "E2E_007 Card - " + System.currentTimeMillis();
        CardModel card = cardService.createCardAsModel(cardName, list.getId());
        assertNotNull(card.getId());

        // 4. GET webhook by id to ensure it is still active
        Response getWebhookResp = webhookService.getWebhookById(webhook.getId());
        assertEquals(getWebhookResp.statusCode(), 200);

        WebhookModel fetchedWebhook = getWebhookResp.as(WebhookModel.class);
        assertEquals(fetchedWebhook.getId(), webhook.getId());
        assertEquals(fetchedWebhook.getActive(), Boolean.TRUE);
    }
}