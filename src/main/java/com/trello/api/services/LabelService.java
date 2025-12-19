package com.trello.api.services;

import com.trello.api.core.BaseService;
import com.trello.api.core.RequestFactory;
import com.trello.api.models.label.LabelModel;
import io.restassured.response.Response;

/**
 * Service for Trello Label endpoints.
 */
public class LabelService extends BaseService {

    private static final String LABELS_ENDPOINT = "/labels";

    public LabelService(RequestFactory requestFactory) {
        super(requestFactory);
    }

    // ---------- CREATE ----------

    /**
     * POST /labels?name=&color=&idBoard=
     */
    public Response createLabel(String name, String color, String boardId) {
        return requestFactory.authenticated()
                .queryParam("name", name)
                .queryParam("color", color)
                .queryParam("idBoard", boardId)
                .when()
                .post(LABELS_ENDPOINT);
    }

    public LabelModel createLabelAsModel(String name, String color, String boardId) {
        Response response = createLabel(name, color, boardId);
        return response.as(LabelModel.class);
    }

    // ---------- GET ----------

    /**
     * GET /labels/{id}
     */
    public Response getLabelById(String labelId) {
        return requestFactory.authenticated()
                .pathParam("id", labelId)
                .when()
                .get(LABELS_ENDPOINT + "/{id}");
    }

    public LabelModel getLabelByIdAsModel(String labelId) {
        Response response = getLabelById(labelId);
        return response.as(LabelModel.class);
    }

    // ---------- UPDATE ----------

    /**
     * PUT /labels/{id}?name=
     */
    public Response updateLabelName(String labelId, String newName) {
        return requestFactory.authenticated()
                .pathParam("id", labelId)
                .queryParam("name", newName)
                .when()
                .put(LABELS_ENDPOINT + "/{id}");
    }

    /**
     * PUT /labels/{id}?color=
     */
    public Response updateLabelColor(String labelId, String newColor) {
        return requestFactory.authenticated()
                .pathParam("id", labelId)
                .queryParam("color", newColor)
                .when()
                .put(LABELS_ENDPOINT + "/{id}");
    }

    // ---------- DELETE ----------

    /**
     * DELETE /labels/{id}
     */
    public Response deleteLabel(String labelId) {
        return requestFactory.authenticated()
                .pathParam("id", labelId)
                .when()
                .delete(LABELS_ENDPOINT + "/{id}");
    }
}