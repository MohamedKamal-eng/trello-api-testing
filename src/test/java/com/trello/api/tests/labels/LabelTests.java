package com.trello.api.tests.labels;

import com.trello.api.models.board.BoardModel;
import com.trello.api.models.label.LabelModel;
import com.trello.api.tests.base.BaseApiTest;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import static org.testng.Assert.*;

/**
 * LABEL module tests – mapped from LABEL sheet.
 */
@Epic("Trello API")
@Feature("Label")
public class LabelTests extends BaseApiTest {

    // ============================================================
    // LABEL_001 – Create label with valid data (Positive)
    // ============================================================
    @Test(description = "LABEL_001 - Create label with valid data")
    @Story("LABEL_001 - Create label with valid data")
    @Severity(SeverityLevel.CRITICAL)
    public void LABEL_001_createLabelWithValidData() {

        Response boardResp = boardService.createBoard("Board LABEL_001", null);
        assertEquals(boardResp.statusCode(), 200);
        BoardModel board = boardResp.as(BoardModel.class);
        registerBoardForCleanup(board.getId());

        Response labelResp = labelService.createLabel("API Label", "green", board.getId());
        assertEquals(labelResp.statusCode(), 200);

        LabelModel label = labelResp.as(LabelModel.class);
        assertNotNull(label.getId());
        assertEquals(label.getName(), "API Label");
        assertEquals(label.getColor(), "green");
        assertEquals(label.getIdBoard(), board.getId());
    }

    // ============================================================
    // LABEL_002 – Create label with invalid color (Negative)
    // ============================================================
    @Test(description = "LABEL_002 - Create label with invalid color")
    @Story("LABEL_002 - Create label with invalid color")
    @Severity(SeverityLevel.CRITICAL)
    public void LABEL_002_createLabelWithInvalidColor() {

        Response boardResp = boardService.createBoard("Board LABEL_002", null);
        BoardModel board = boardResp.as(BoardModel.class);
        registerBoardForCleanup(board.getId());

        Response resp = labelService.createLabel("Bad Color", "invalidColor123", board.getId());

        int status = resp.statusCode();
        assertTrue(status == 400 || status == 404);

        String id = resp.jsonPath().getString("id");
        assertTrue(id == null || id.isEmpty());
    }

    // ============================================================
    // LABEL_003 – Create label without board id (Negative)
    // ============================================================
    @Test(description = "LABEL_003 - Create label without board id")
    @Story("LABEL_003 - Create label without board id")
    @Severity(SeverityLevel.CRITICAL)
    public void LABEL_003_createLabelWithoutBoardIdNotAllowed() {

        Response resp = labelService.createLabel("No Board Label", "blue", "");

        assertEquals(resp.statusCode(), 400);

        LabelModel model = resp.as(LabelModel.class);
        assertNull(model.getId());
    }

    // ============================================================
    // LABEL_004 – Get label by valid id (Positive)
    // ============================================================
    @Test(description = "LABEL_004 - Get label by valid id")
    @Story("LABEL_004 - Get label by valid id")
    @Severity(SeverityLevel.CRITICAL)
    public void LABEL_004_getLabelByValidId() {

        Response boardResp = boardService.createBoard("Board LABEL_004", null);
        BoardModel board = boardResp.as(BoardModel.class);
        registerBoardForCleanup(board.getId());

        LabelModel created = labelService.createLabelAsModel("Fetch Label", "red", board.getId());
        assertNotNull(created.getId());

        Response getResp = labelService.getLabelById(created.getId());
        assertEquals(getResp.statusCode(), 200);

        LabelModel fetched = getResp.as(LabelModel.class);
        assertEquals(fetched.getId(), created.getId());
        assertEquals(fetched.getName(), "Fetch Label");
        assertEquals(fetched.getColor(), "red");
    }

    // ============================================================
    // LABEL_005 – Get label with invalid id (Negative)
    // ============================================================
    @Test(description = "LABEL_005 - Get label with invalid id")
    @Story("LABEL_005 - Get label with invalid id")
    @Severity(SeverityLevel.NORMAL)
    public void LABEL_005_getLabelWithInvalidIdNotAllowed() {

        Response resp = labelService.getLabelById("invalidLabel123");

        int status = resp.statusCode();
        assertTrue(status == 400 || status == 404);

        String body = resp.getBody().asString();
        assertNotNull(body);
    }

    // ============================================================
    // LABEL_006 – Update label name with valid id (Positive)
    // ============================================================
    @Test(description = "LABEL_006 - Update label name with valid id")
    @Story("LABEL_006 - Update label name with valid id")
    @Severity(SeverityLevel.NORMAL)
    public void LABEL_006_updateLabelNameWithValidId() {

        Response boardResp = boardService.createBoard("Board LABEL_006", null);
        BoardModel board = boardResp.as(BoardModel.class);

        LabelModel created = labelService.createLabelAsModel("Old Name", "green", board.getId());

        String newName = "Updated Name";
        Response updateResp = labelService.updateLabelName(created.getId(), newName);

        assertEquals(updateResp.statusCode(), 200);

        LabelModel updated = updateResp.as(LabelModel.class);
        assertEquals(updated.getName(), newName);
        assertEquals(updated.getId(), created.getId());
    }

    // ============================================================
    // LABEL_007 – Update label color with valid id (Positive)
    // ============================================================
    @Test(description = "LABEL_007 - Update label color with valid id")
    @Story("LABEL_007 - Update label color with valid id")
    @Severity(SeverityLevel.NORMAL)
    public void LABEL_007_updateLabelColorWithValidId() {

        Response boardResp = boardService.createBoard("Board LABEL_007", null);
        BoardModel board = boardResp.as(BoardModel.class);

        LabelModel created = labelService.createLabelAsModel("Color Change", "green", board.getId());

        Response updateResp = labelService.updateLabelColor(created.getId(), "yellow");
        assertEquals(updateResp.statusCode(), 200);

        LabelModel updated = updateResp.as(LabelModel.class);
        assertEquals(updated.getColor(), "yellow");
        assertEquals(updated.getId(), created.getId());
    }

    // ============================================================
    // LABEL_008 – Delete label with valid id (Positive)
    // ============================================================
    @Test(description = "LABEL_008 - Delete label with valid id")
    @Story("LABEL_008 - Delete label with valid id")
    @Severity(SeverityLevel.CRITICAL)
    public void LABEL_008_deleteLabelWithValidId() {

        Response boardResp = boardService.createBoard("Board LABEL_008", null);
        BoardModel board = boardResp.as(BoardModel.class);

        LabelModel created = labelService.createLabelAsModel("Delete Label", "red", board.getId());

        Response deleteResp = labelService.deleteLabel(created.getId());
        int status = deleteResp.statusCode();

        assertTrue(status == 200 || status == 204);

        Response getResp = labelService.getLabelById(created.getId());
        assertTrue(getResp.statusCode() == 400 || getResp.statusCode() == 404);
    }

    // ============================================================
    // LABEL_009 – Delete label with invalid id (Negative)
    // ============================================================
    @Test(description = "LABEL_009 - Delete label with invalid id")
    @Story("LABEL_009 - Delete label with invalid id")
    @Severity(SeverityLevel.NORMAL)
    public void LABEL_009_deleteLabelWithInvalidIdNotAllowed() {

        Response resp = labelService.deleteLabel("invalidLabel123");

        int status = resp.statusCode();
        assertTrue(status == 400 || status == 404);

        assertNotNull(resp.getBody().asString());
    }
}