package com.trello.api.tests.webhooks;

import com.trello.api.models.board.BoardModel;
import com.trello.api.models.webhook.WebhookModel;
import com.trello.api.services.WebhookService;
import com.trello.api.tests.base.BaseApiTest;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import static org.testng.Assert.*;

/**
 * WEBHOOK module tests – mapped from WEBHOOK sheet in Trello_API_All_TestCases_MultiSheet.xlsx.
 */
@Epic("Trello API")
@Feature("Webhook")
public class WebhookTests extends BaseApiTest {


    // ============================================================
    // WEBHOOK_001 – Create webhook for existing board with valid callback URL (Positive, High)
    // ============================================================
    @Test(description = "WEBHOOK_001 - Create webhook for existing board with valid callback URL")
    @Story("WEBHOOK_001 - Create webhook for existing board with valid callback URL")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that a webhook can be created for an existing board when a valid callback URL is provided.")
    public void WEBHOOK_001_createWebhookForExistingBoardWithValidCallbackUrl() {

        String boardName = "API Board WEBHOOK_001 - " + System.currentTimeMillis();
        Response boardResp = boardService.createBoard(boardName, null);
        assertEquals(boardResp.statusCode(), 200);
        BoardModel board = boardResp.as(BoardModel.class);
        registerBoardForCleanup(board.getId());
        assertNotNull(board.getId(), "Precondition: board id should not be null.");

        String callbackUrl = webhookService.buildCallbackUrl();
        Response webhookResp = webhookService.createWebhook(callbackUrl, board.getId(), true);

        assertEquals(webhookResp.statusCode(), 200,
                "Status code should be 200 when creating webhook with valid data.");

        WebhookModel webhook = webhookResp.as(WebhookModel.class);
        assertNotNull(webhook.getId(), "Webhook id should not be null.");
        assertEquals(webhook.getCallbackURL(), callbackUrl,
                "callbackURL should match the one sent in the request.");
        assertEquals(webhook.getIdModel(), board.getId(),
                "idModel should match the board id used.");
        assertEquals(webhook.getActive(), Boolean.TRUE,
                "active flag should reflect the requested value.");
    }

    // ============================================================
    // WEBHOOK_002 – Create webhook with invalid callback URL (Negative, High)
    // ============================================================
    @Test(description = "WEBHOOK_002 - Create webhook with invalid callback URL")
    @Story("WEBHOOK_002 - Create webhook with invalid callback URL")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that creating a webhook with invalid callback URL is rejected.")
    public void WEBHOOK_002_createWebhookWithInvalidCallbackUrlNotAllowed() {

        String boardName = "API Board WEBHOOK_002 - " + System.currentTimeMillis();
        Response boardResp = boardService.createBoard(boardName, null);
        assertEquals(boardResp.statusCode(), 200);
        BoardModel board = boardResp.as(BoardModel.class);
        registerBoardForCleanup(board.getId());
        assertNotNull(board.getId());

        String invalidCallbackUrl = "htp:/invalid";

        Response webhookResp = webhookService.createWebhook(invalidCallbackUrl, board.getId(), true);

        int status = webhookResp.statusCode();
        assertEquals(status, 400,
                "Expected 400 for invalid callback URL (adjust if Trello uses another documented code).");

        String body = webhookResp.getBody().asString();
        assertNotNull(body, "Error body should not be null for invalid callback URL.");

        WebhookModel webhook = webhookResp.as(WebhookModel.class);
        assertTrue(webhook.getId() == null || webhook.getId().isEmpty(),
                "No valid webhook id should be returned for invalid callback URL.");
    }

    // ============================================================
    // WEBHOOK_003 – Create webhook without authentication (Negative, High)
    // ============================================================
    @Test(description = "WEBHOOK_003 - Create webhook without authentication")
    @Story("WEBHOOK_003 - Create webhook without authentication")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that creating a webhook without authentication (no key/token) is rejected.")
    public void WEBHOOK_003_createWebhookWithoutAuthenticationNotAllowed() {

        String boardName = "API Board WEBHOOK_003 - " + System.currentTimeMillis();
        Response boardResp = boardService.createBoard(boardName, null);
        assertEquals(boardResp.statusCode(), 200);
        BoardModel board = boardResp.as(BoardModel.class);
        registerBoardForCleanup(board.getId());
        assertNotNull(board.getId());

        String callbackUrl = webhookService.buildCallbackUrl();

        Response webhookResp =
                webhookService.createWebhookWithoutAuth(callbackUrl, board.getId(), true);

        int status = webhookResp.statusCode();
        assertTrue(status == 400 || status == 401 || status == 403,
                "Expected 401 or 403 for unauthenticated webhook creation, but was " + status);

        String body = webhookResp.getBody().asString();
        assertNotNull(body, "Error body should not be null for unauthenticated webhook request.");
    }

    // ============================================================
    // WEBHOOK_004 – Get webhook by valid id (Positive, High)
    // ============================================================
    @Test(description = "WEBHOOK_004 - Get webhook by valid id")
    @Story("WEBHOOK_004 - Get webhook by valid id")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that an existing webhook can be retrieved by its id.")
    public void WEBHOOK_004_getWebhookByValidId() {

        String boardName = "API Board WEBHOOK_004 - " + System.currentTimeMillis();
        Response boardResp = boardService.createBoard(boardName, null);
        assertEquals(boardResp.statusCode(), 200);
        BoardModel board = boardResp.as(BoardModel.class);
        registerBoardForCleanup(board.getId());
        assertNotNull(board.getId());

        String callbackUrl = webhookService.buildCallbackUrl();
        WebhookModel createdWebhook =
                webhookService.createWebhookAsModel(callbackUrl, board.getId(), true);
        assertNotNull(createdWebhook.getId(), "Precondition: webhook id should not be null.");

        Response getResp = webhookService.getWebhookById(createdWebhook.getId());

        assertEquals(getResp.statusCode(), 200,
                "Status code should be 200 for valid webhook id.");

        WebhookModel fetched = getResp.as(WebhookModel.class);
        assertEquals(fetched.getId(), createdWebhook.getId(),
                "Fetched webhook id should match the created webhook id.");
        assertEquals(fetched.getCallbackURL(), callbackUrl,
                "Fetched callbackURL should match the original callbackURL.");
        assertEquals(fetched.getIdModel(), board.getId(),
                "Fetched idModel should match the board id.");
    }

    // ============================================================
    // WEBHOOK_005 – Get webhook with invalid id (Negative, Medium)
    // ============================================================
    @Test(description = "WEBHOOK_005 - Get webhook with invalid id")
    @Story("WEBHOOK_005 - Get webhook with invalid id")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify that retrieving a webhook with invalid/non-existing id returns error/not found.")
    public void WEBHOOK_005_getWebhookWithInvalidIdNotFound() {

        String invalidWebhookId = "invalidWebhook123";

        Response getResp = webhookService.getWebhookById(invalidWebhookId);

        int status = getResp.statusCode();
        assertTrue(status == 400 || status == 404,
                "Expected 400 or 404 when retrieving webhook with invalid id, but was " + status);

        String body = getResp.getBody().asString();
        assertNotNull(body, "Error body should not be null for invalid webhook id.");
    }

    // ============================================================
    // WEBHOOK_006 – Update webhook callbackURL with valid id (Positive, Medium)
    // ============================================================
    @Test(description = "WEBHOOK_006 - Update webhook callbackURL with valid id")
    @Story("WEBHOOK_006 - Update webhook callbackURL with valid id")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify that the callbackURL of an existing webhook can be updated.")
    public void WEBHOOK_006_updateWebhookCallbackUrlWithValidId() {

        String boardName = "API Board WEBHOOK_006 - " + System.currentTimeMillis();
        Response boardResp = boardService.createBoard(boardName, null);
        assertEquals(boardResp.statusCode(), 200);
        BoardModel board = boardResp.as(BoardModel.class);
        registerBoardForCleanup(board.getId());
        assertNotNull(board.getId());

        String originalCallbackUrl = webhookService.buildCallbackUrl();
        WebhookModel created =
                webhookService.createWebhookAsModel(originalCallbackUrl, board.getId(), true);
        assertNotNull(created.getId(), "Precondition: webhook id should not be null.");

        String newCallbackUrl = webhookService.updatedCallbackUrl();
        Response updateResp =
                webhookService.updateWebhookCallbackUrl(created.getId(), newCallbackUrl);

        assertEquals(updateResp.statusCode(), 200,
                "Status code should be 200 when updating webhook callbackURL.");

        WebhookModel updated = updateResp.as(WebhookModel.class);
        assertEquals(updated.getId(), created.getId(),
                "Webhook id should remain the same after update.");
        assertEquals(updated.getCallbackURL(), newCallbackUrl,
                "callbackURL should be updated to the new value.");

        Response getResp = webhookService.getWebhookById(created.getId());
        assertEquals(getResp.statusCode(), 200);

        WebhookModel fetched = getResp.as(WebhookModel.class);
        assertEquals(fetched.getCallbackURL(), newCallbackUrl,
                "Fetched webhook should reflect the updated callbackURL.");
        assertEquals(fetched.getIdModel(), board.getId(),
                "Webhook should still be linked to the same board.");
    }

    // ============================================================
    // WEBHOOK_007 – Delete webhook with valid id (Positive, High)
    // ============================================================
    @Test(description = "WEBHOOK_007 - Delete webhook with valid id")
    @Story("WEBHOOK_007 - Delete webhook with valid id")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that a webhook can be deleted successfully using a valid id.")
    public void WEBHOOK_007_deleteWebhookWithValidId() {

        String boardName = "API Board WEBHOOK_007 - " + System.currentTimeMillis();
        Response boardResp = boardService.createBoard(boardName, null);
        assertEquals(boardResp.statusCode(), 200);
        BoardModel board = boardResp.as(BoardModel.class);
        registerBoardForCleanup(board.getId());
        assertNotNull(board.getId());

        String callbackUrl = webhookService.buildCallbackUrl();
        WebhookModel created =
                webhookService.createWebhookAsModel(callbackUrl, board.getId(), true);
        assertNotNull(created.getId(), "Precondition: webhook id should not be null.");

        Response deleteResp = webhookService.deleteWebhook(created.getId());
        int deleteStatus = deleteResp.statusCode();
        assertTrue(deleteStatus == 200 || deleteStatus == 204,
                "Expected 200 or 204 when deleting existing webhook, but was " + deleteStatus);

        Response getResp = webhookService.getWebhookById(created.getId());
        int getStatus = getResp.statusCode();
        assertTrue(getStatus == 400 || getStatus == 404,
                "After delete, expected 400 or 404 when fetching webhook, but was " + getStatus);
    }

    // ============================================================
    // WEBHOOK_008 – Delete webhook with invalid id (Negative, Medium)
    // ============================================================
    @Test(description = "WEBHOOK_008 - Delete webhook with invalid id")
    @Story("WEBHOOK_008 - Delete webhook with invalid id")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify that deleting a webhook with invalid id returns error/not found.")
    public void WEBHOOK_008_deleteWebhookWithInvalidIdNotAllowed() {

        String invalidWebhookId = "invalidWebhook123";

        Response deleteResp = webhookService.deleteWebhook(invalidWebhookId);

        int status = deleteResp.statusCode();
        assertTrue(status == 400 || status == 404,
                "Expected 400 or 404 when deleting webhook with invalid id, but was " + status);

        String body = deleteResp.getBody().asString();
        assertNotNull(body, "Error body should not be null for invalid webhook delete.");
    }

    // ============================================================
    // WEBHOOK_009 – Create webhook without idModel (Negative, High)
    // ============================================================
    @Test(description = "WEBHOOK_009 - Create webhook without idModel")
    @Story("WEBHOOK_009 - Create webhook without idModel")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that creating a webhook without required idModel is rejected.")
    public void WEBHOOK_009_createWebhookWithoutIdModelNotAllowed() {

        String callbackUrl = webhookService.buildCallbackUrl();

        Response webhookResp = webhookService.createWebhookWithoutIdModel(callbackUrl, true);

        int status = webhookResp.statusCode();
        assertEquals(status, 400,
                "Expected 400 when idModel is missing for webhook creation.");

        String body = webhookResp.getBody().asString();
        assertNotNull(body, "Error body should not be null when idModel is missing.");

        assertFalse(body.contains("\"id\""),
                "Error response should not contain a JSON webhook 'id' field when idModel is missing.");
    }
}