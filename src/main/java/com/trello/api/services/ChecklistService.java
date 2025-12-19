package com.trello.api.services;

import com.trello.api.core.BaseService;
import com.trello.api.core.RequestFactory;
import com.trello.api.models.checklist.ChecklistModel;
import io.restassured.response.Response;

/**
 * Service for Trello Checklist endpoints.
 * Tests should use only this layer (not RestAssured directly).
 */
public class ChecklistService extends BaseService {

    private static final String CHECKLISTS_ENDPOINT = "/checklists";

    public ChecklistService(RequestFactory requestFactory) {
        super(requestFactory);
    }

    // ---------- CREATE ----------

    /**
     * POST /checklists?name=&idCard=
     */
    public Response createChecklist(String name, String cardId) {
        return requestFactory.authenticated()
                .queryParam("name", name)
                .queryParam("idCard", cardId)
                .when()
                .post(CHECKLISTS_ENDPOINT);
    }

    public ChecklistModel createChecklistAsModel(String name, String cardId) {
        Response response = createChecklist(name, cardId);
        int status = response.getStatusCode();
        if (status != 200) {
            org.testng.Assert.fail(
                    "Expected 200 when creating checklist, but got " + status +
                            " with body: " + response.asString()
            );
        }
        return response.as(ChecklistModel.class);
    }

    // ---------- GET ----------

    /**
     * GET /checklists/{id}
     */
    public Response getChecklistById(String checklistId) {
        return requestFactory.authenticated()
                .pathParam("id", checklistId)
                .when()
                .get(CHECKLISTS_ENDPOINT + "/{id}");
    }

    public ChecklistModel getChecklistByIdAsModel(String checklistId) {
        Response response = getChecklistById(checklistId);
        return response.as(ChecklistModel.class);
    }

    // ---------- UPDATE ----------

    /**
     * PUT /checklists/{id}?name=<newName>
     */
    public Response updateChecklistName(String checklistId, String newName) {
        return requestFactory.authenticated()
                .pathParam("id", checklistId)
                .queryParam("name", newName)
                .when()
                .put(CHECKLISTS_ENDPOINT + "/{id}");
    }

    public ChecklistModel updateChecklistNameAsModel(String checklistId, String newName) {
        Response response = updateChecklistName(checklistId, newName);
        return response.as(ChecklistModel.class);
    }

    // ---------- DELETE ----------

    /**
     * DELETE /checklists/{id}
     */
    public Response deleteChecklist(String checklistId) {
        return requestFactory.authenticated()
                .pathParam("id", checklistId)
                .when()
                .delete(CHECKLISTS_ENDPOINT + "/{id}");
    }
}