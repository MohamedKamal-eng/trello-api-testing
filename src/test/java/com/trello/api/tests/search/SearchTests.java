package com.trello.api.tests.search;

import com.trello.api.models.board.BoardModel;
import com.trello.api.models.card.CardModel;
import com.trello.api.models.label.LabelModel;
import com.trello.api.models.list.ListModel;
import com.trello.api.tests.base.BaseApiTest;
import com.trello.api.tests.base.BaseSearchTest;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import java.util.List;

import static org.testng.Assert.*;

/**
 * SEARCH module tests – mapped from SEARCH sheet in Trello_API_All_TestCases_MultiSheet.xlsx.
 */
@Epic("Trello API")
@Feature("Search")
public class SearchTests extends BaseSearchTest {

    // ============================================================
    // SEARCH_001 – Search for card by full card name (Positive, High)
    // ============================================================
    @Test(description = "SEARCH_001 - Search for card by full card name")
    @Story("SEARCH_001 - Search for card by full card name")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that search returns a card when full card name is used.")
    public void SEARCH_001_searchForCardByFullCardName() throws InterruptedException {
        BoardModel board = getSearchBoard();
        CardModel card  = getSearchCard();

        assertNotNull(board, "Search fixture board must be initialized.");
        assertNotNull(card, "Search fixture card must be initialized.");

        String cardName = card.getName();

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
                    null
            );

            assertEquals(searchResp.statusCode(), 200,
                    "Status code should be 200 for valid search.");

            List<String> cardIds   = searchResp.jsonPath().getList("cards.id");
            List<String> cardNames = searchResp.jsonPath().getList("cards.name");

            if (cardIds != null && cardIds.contains(card.getId())) {
                found = true;
                assertNotNull(cardNames, "cards.name list should not be null.");
                assertTrue(cardNames.contains(cardName),
                        "Search results should include the fixture card name.");
                break;
            }

            Thread.sleep(sleepMillis);
        }

        assertTrue(found,
                "Search results should include the fixture card id within "
                        + (maxAttempts * sleepMillis / 1000) + " seconds. Last body: " + lastBody);
    }

    // ============================================================
    // SEARCH_002 – Search for board by partial name (Positive, Medium)
    // ============================================================
    @Test(description = "SEARCH_002 - Search for board by partial name")
    @Story("SEARCH_002 - Search for board by partial name")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify that search can find boards by partial name.")
    public void SEARCH_002_searchForBoardByPartialName() {

        String uniqueSuffix = "SEARCH_002_" + System.currentTimeMillis();
        String fullBoardName = "API Board Partial " + uniqueSuffix;
        Response boardResp = boardService.createBoard(fullBoardName, null);
        assertEquals(boardResp.statusCode(), 200);
        BoardModel board = boardResp.as(BoardModel.class);
        registerBoardForCleanup(board.getId());
        assertNotNull(board.getId());

        String partialQuery = "Partial " + uniqueSuffix;

        Response searchResp = searchService.searchAuthenticated(
                partialQuery,
                "boards",
                null,
                null,
                null,
                null
        );

        assertEquals(searchResp.statusCode(), 200,
                "Status code should be 200 for search by partial name.");

        List<String> boardIds   = searchResp.jsonPath().getList("boards.id");
        List<String> boardNames = searchResp.jsonPath().getList("boards.name");

        assertNotNull(boardIds);
        assertNotNull(boardNames);
        assertTrue(boardIds.contains(board.getId()),
                "Search results should include the created board id.");
        assertTrue(boardNames.contains(fullBoardName),
                "Search results should include the created full board name.");
    }

    // ============================================================
    // SEARCH_003 – Search with query returning no results (Positive, Low)
    // ============================================================
    @Test(description = "SEARCH_003 - Search with query returning no results")
    @Story("SEARCH_003 - Search with query returning no results")
    @Severity(SeverityLevel.MINOR)
    @Description("Verify behavior when search query matches no boards or cards.")
    public void SEARCH_003_searchWithQueryReturningNoResults() {

        String impossibleQuery = "string-with-no-matches-xyz-" + System.currentTimeMillis();

        Response searchResp = searchService.searchAuthenticated(
                impossibleQuery,
                "boards,cards",
                null,
                null,
                null,
                null
        );

        assertEquals(searchResp.statusCode(), 200,
                "Status code should still be 200 when no results are found.");

        List<?> boards = searchResp.jsonPath().getList("boards");
        List<?> cards  = searchResp.jsonPath().getList("cards");

        assertNotNull(boards, "boards array should be present (even if empty).");
        assertNotNull(cards, "cards array should be present (even if empty).");
        assertEquals(boards.size(), 0, "boards array should be empty for no-match query.");
        assertEquals(cards.size(), 0, "cards array should be empty for no-match query.");
    }

    // ============================================================
    // SEARCH_004 – Search without query parameter (Negative, Medium)
    // ============================================================
    @Test(description = "SEARCH_004 - Search without query parameter")
    @Story("SEARCH_004 - Search without query parameter")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify that calling search without query returns validation error.")
    public void SEARCH_004_searchWithoutQueryParameterNotAllowed() {

        Response searchResp = searchService.searchAuthenticated(
                null,
                "boards,cards",
                null,
                null,
                null,
                null
        );

        int status = searchResp.statusCode();
        assertEquals(status, 400,
                "Expected 400 for missing query parameter. " +
                        "If Trello uses another documented code, adjust here.");

        String body = searchResp.getBody().asString();
        assertNotNull(body, "Error body should not be null when query is missing.");
    }

    // ============================================================
    // SEARCH_005 – Search without authentication (Negative, High)
    // ============================================================
    @Test(description = "SEARCH_005 - Search without authentication")
    @Story("SEARCH_005 - Search without authentication")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that search without auth (no key/token) is rejected.")
    public void SEARCH_005_searchWithoutAuthenticationNotAllowed() {

        Response searchResp = searchService.searchUnauthenticated(
                "any-query",
                "cards",
                null,
                null,
                null,
                null
        );

        int status = searchResp.statusCode();
        assertTrue( status == 400 || status == 401 || status == 403,
                "Expected 400 or 401 or 403 for unauthenticated search, but was " + status);

        String body = searchResp.getBody().asString();
        assertNotNull(body, "Error body should not be null for unauthenticated search.");
    }

    // ============================================================
    // SEARCH_006 – Search with high limit and paging (Positive, Medium)
    // ============================================================
    @Test(description = "SEARCH_006 - Search with high limit and paging")
    @Story("SEARCH_006 - Search with high limit and paging")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify that search honors limit and paging parameters.")
    public void SEARCH_006_searchWithHighLimitAndPaging() {

        String boardName = "API Board SEARCH_006 - " + System.currentTimeMillis();
        Response boardResp = boardService.createBoard(boardName, null);
        assertEquals(boardResp.statusCode(), 200);
        BoardModel board = boardResp.as(BoardModel.class);
        registerBoardForCleanup(board.getId());
        assertNotNull(board.getId());

        String listName = "API List SEARCH_006 - " + System.currentTimeMillis();
        ListModel list = listService.createListAsModel(board.getId(), listName);
        assertNotNull(list.getId());

        String keyword = "PagingCard";
        for (int i = 0; i < 5; i++) {
            String cardName = keyword + "_"
                    + i + "_" + System.currentTimeMillis();
            CardModel card = cardService.createCardAsModel(cardName, list.getId());
            assertNotNull(card.getId());
        }

        int limit = 2;

        Response page0Resp = searchService.searchAuthenticated(
                keyword,
                "cards",
                limit,
                0,
                null,
                null
        );
        assertEquals(page0Resp.statusCode(), 200);

        List<?> page0Cards = page0Resp.jsonPath().getList("cards");
        assertNotNull(page0Cards);
        assertTrue(page0Cards.size() <= limit,
                "Number of returned cards should not exceed limit for page 0.");

        Response page1Resp = searchService.searchAuthenticated(
                keyword,
                "cards",
                limit,
                1,
                null,
                null
        );
        assertEquals(page1Resp.statusCode(), 200);

        List<?> page1Cards = page1Resp.jsonPath().getList("cards");
        assertNotNull(page1Cards);
        assertTrue(page1Cards.size() <= limit,
                "Number of returned cards should not exceed limit for page 1.");

    }

    // ============================================================
    // SEARCH_007 – Search cards filtered by board and label (Positive, Medium)
    // ============================================================
    @Test(description = "SEARCH_007 - Search cards filtered by board and label")
    @Story("SEARCH_007 - Search cards filtered by board and label")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify that search returns cards filtered by board and label.")
    public void SEARCH_007_searchCardsFilteredByBoardAndLabel() {

        String boardName = "API Board SEARCH_007 - " + System.currentTimeMillis();
        Response boardResp = boardService.createBoard(boardName, null);
        assertEquals(boardResp.statusCode(), 200);
        BoardModel board = boardResp.as(BoardModel.class);
        registerBoardForCleanup(board.getId());
        assertNotNull(board.getId());

        String listName = "API List SEARCH_007 - " + System.currentTimeMillis();
        ListModel list = listService.createListAsModel(board.getId(), listName);
        assertNotNull(list.getId());

        String labelName = "SearchLabel_" + System.currentTimeMillis();
        LabelModel label = labelService.createLabelAsModel(labelName, "green", board.getId());
        assertNotNull(label.getId());

        String cardName = "CardWithLabel_SEARCH_007_" + System.currentTimeMillis();
        CardModel card = cardService.createCardAsModel(cardName, list.getId());
        assertNotNull(card.getId());
        assertEquals(card.getIdBoard(), board.getId());

        Response attachResp = cardLabelService.addExistingLabelToCard(card.getId(), label.getId());
        int attachStatus = attachResp.statusCode();
        assertTrue(attachStatus == 200 || attachStatus == 201,
                "Expected 200 or 201 when attaching label to card, but was " + attachStatus);

        Response searchResp = searchService.searchAuthenticated(
                "",
                "cards",
                null,
                null,
                board.getId(),
                label.getId()
        );

        assertEquals(searchResp.statusCode(), 200,
                "Status code should be 200 for filtered search.");

        List<String> resultCardIds    = searchResp.jsonPath().getList("cards.id");
        List<String> resultCardBoards = searchResp.jsonPath().getList("cards.idBoard");
        List<List<String>> resultCardLabelIds = searchResp.jsonPath().getList("cards.idLabels");

        assertNotNull(resultCardIds, "cards.id list should not be null.");
        assertNotNull(resultCardBoards, "cards.idBoard list should not be null.");
        assertNotNull(resultCardLabelIds, "cards.idLabels list should not be null.");

        assertTrue(resultCardIds.contains(card.getId()),
                "Search results should include the card with the given label and board.");

        for (int i = 0; i < resultCardIds.size(); i++) {
            assertEquals(resultCardBoards.get(i), board.getId(),
                    "Each returned card should belong to the specified board.");

            List<String> labelIdsForCard = resultCardLabelIds.get(i);
            assertNotNull(labelIdsForCard, "Each card's idLabels should not be null.");
            assertTrue(labelIdsForCard.contains(label.getId()),
                    "Each returned card should contain the specified label id.");
        }
    }
}