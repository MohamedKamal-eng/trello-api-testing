package com.trello.api.tests.base;

import com.trello.api.config.ApiConfig;
import com.trello.api.core.AllureTestListener;
import com.trello.api.core.RequestFactory;
import com.trello.api.services.*;
import io.qameta.allure.Epic;
import io.restassured.response.Response;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Listeners;

import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Properties;

/**
 * Base for all API tests.
 * - Loads config
 * - Creates RequestFactory
 * - Creates service instances
 *
 * NO direct RestAssured calls from test classes – they only use services + models.
 */
@Epic("Trello API")
@Listeners({AllureTestListener.class})
public abstract class BaseApiTest {

    protected String baseUrl;
    protected String apiKey;
    protected String apiToken;

    protected RequestFactory requestFactory;

    protected BoardService boardService;
    protected ListService listService;
    protected CardService cardService;
    protected ChecklistService checklistService;
    protected CommentService commentService;
    protected LabelService labelService;
    protected OrganizationService organizationService;
    protected SearchService searchService;
    protected CardLabelService cardLabelService;
    protected WebhookService webhookService;
    protected ActionService actionService;

    private List<String> boardsToCleanup;

    @BeforeClass(alwaysRun = true)
    public void globalSetUp() {
        baseUrl = ApiConfig.getBaseUrl();
        apiKey = ApiConfig.getApiKey();
        apiToken = ApiConfig.getApiToken();

        requestFactory = new RequestFactory();

        boardService = new BoardService(requestFactory);
        listService = new ListService(requestFactory);
        cardService = new CardService(requestFactory);
        checklistService = new ChecklistService(requestFactory);
        commentService = new CommentService(requestFactory);
        labelService = new LabelService(requestFactory);
        organizationService = new OrganizationService(requestFactory);
        searchService = new SearchService(requestFactory);
        cardLabelService = new CardLabelService(requestFactory);
        webhookService = new WebhookService(requestFactory);
        actionService = new ActionService(requestFactory);

        boardsToCleanup = Collections.synchronizedList(new ArrayList<>());

        writeAllureEnvironment();
    }

    protected void registerBoardForCleanup(String boardId) {
        if (boardId != null && !boardId.isBlank()) {
            boardsToCleanup.add(boardId);
        }
    }

    /**
     * After each test method, delete all boards that the test registered.
     * This avoids touching any "real" boards that were not created by tests.
     */
    @AfterMethod(alwaysRun = true)
    public void cleanupBoards() {
        synchronized (boardsToCleanup) {
            for (String boardId : boardsToCleanup) {
                try {
                    Response resp = boardService.deleteBoard(boardId);
                    int status = resp.getStatusCode();
                    if (status != 200 && status != 204) {
                        System.out.println("[CLEANUP] Failed to delete board " + boardId
                                + " (status = " + status + ")");
                    }
                } catch (Exception e) {
                    System.out.println("[CLEANUP] Exception while deleting board " + boardId
                            + ": " + e.getMessage());
                }
            }
            boardsToCleanup.clear();
        }
    }

    /**
     * Writes environment.properties into the Allure results directory.
     * Uses the system property 'allure.results.directory' (set by Surefire),
     * or defaults to 'allure-results'.
     */
    private void writeAllureEnvironment() {
        try {
            String resultsDir = System.getProperty("allure.results.directory", "allure-results");
            Path dir = Paths.get(resultsDir);
            Files.createDirectories(dir);

            Path envFile = dir.resolve("environment.properties");

            Properties props = new Properties();
            props.setProperty("baseUrl", baseUrl != null ? baseUrl : "undefined");
            props.setProperty("environment", "Local");
            props.setProperty("apiKeyConfigured", String.valueOf(apiKey != null && !apiKey.isBlank()));
            props.setProperty("apiTokenConfigured", String.valueOf(apiToken != null && !apiToken.isBlank()));

            try (OutputStream os = Files.newOutputStream(envFile)) {
                props.store(os, "Allure environment");
            }

            System.out.println("[ALLURE] environment.properties written to " + envFile.toAbsolutePath());
        } catch (Exception e) {
            System.out.println("[ALLURE] Failed to write environment.properties: " + e.getMessage());
        }
    }
}