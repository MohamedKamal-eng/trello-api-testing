package com.trello.api.services;

import com.trello.api.core.BaseService;
import com.trello.api.core.RequestFactory;
import com.trello.api.models.action.ActionModel;
import io.restassured.response.Response;

/**
 * Service for Trello Action endpoints.
 *
 * Excel endpoints:
 *   - GET    /1/actions/{id}    → here: /actions/{id}
 *   - DELETE /1/actions/{id}    → here: /actions/{id}
 */
public class ActionService extends BaseService {

    private static final String ACTIONS_ENDPOINT = "/actions";

    public ActionService(RequestFactory requestFactory) {
        super(requestFactory);
    }

    // ---------- GET ----------

    /**
     * GET /actions/{id}
     */
    public Response getActionById(String actionId) {
        return requestFactory.authenticated()
                .pathParam("id", actionId)
                .when()
                .get(ACTIONS_ENDPOINT + "/{id}");
    }

    public ActionModel getActionByIdAsModel(String actionId) {
        Response response = getActionById(actionId);
        return response.as(ActionModel.class);
    }

    // ---------- DELETE ----------

    /**
     * DELETE /actions/{id}
     */
    public Response deleteAction(String actionId) {
        return requestFactory.authenticated()
                .pathParam("id", actionId)
                .when()
                .delete(ACTIONS_ENDPOINT + "/{id}");
    }
}