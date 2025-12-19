package com.trello.api.tests.base;

import com.trello.api.models.board.BoardModel;
import com.trello.api.models.card.CardModel;
import com.trello.api.models.list.ListModel;
import io.restassured.response.Response;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;

import static org.testng.Assert.*;

public class BaseSearchTest extends BaseApiTest {

    protected BoardModel searchBoard;
    protected ListModel searchList;
    protected CardModel searchCard;

    @BeforeClass(alwaysRun = true)
    public void setUpSearchFixtures() {
        // 1) Create board (do NOT register for cleanup here, we’ll clean after class)
        String boardName = "SEARCH_FIXTURE_BOARD_" + System.currentTimeMillis();
        Response boardResp = boardService.createBoard(boardName, null);
        assertEquals(boardResp.statusCode(), 200, "Precondition: board creation must be 200.");
        searchBoard = boardResp.as(BoardModel.class);
        assertNotNull(searchBoard.getId(), "Precondition: search fixture board id must not be null.");

        // 2) Create list
        String listName = "SEARCH_FIXTURE_LIST_" + System.currentTimeMillis();
        searchList = listService.createListAsModel(searchBoard.getId(), listName);
        assertNotNull(searchList.getId(), "Precondition: search fixture list id must not be null.");

        // 3) Create card with stable, known name
        String cardName = "SEARCH_FIXTURE_CARD_" + System.currentTimeMillis();
        searchCard = cardService.createCardAsModel(cardName, searchList.getId());
        assertNotNull(searchCard.getId(), "Precondition: search fixture card id must not be null.");
    }

    @AfterClass(alwaysRun = true)
    public void tearDownSearchFixtures() {
        if (searchBoard != null && searchBoard.getId() != null) {
            try {
                Response deleteResp = boardService.deleteBoard(searchBoard.getId());
                System.out.println("[SEARCH_FIXTURE] Deleted search fixture board "
                        + searchBoard.getId() + " with status " + deleteResp.statusCode());
            } catch (Exception e) {
                System.out.println("[SEARCH_FIXTURE] Failed to delete search fixture board: " + e.getMessage());
            }
        }
    }

    protected BoardModel getSearchBoard() { return searchBoard; }
    protected ListModel getSearchList()  { return searchList; }
    protected CardModel getSearchCard()  { return searchCard; }
}