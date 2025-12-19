package com.trello.api.services;

import com.trello.api.core.BaseService;
import com.trello.api.core.RequestFactory;
import com.trello.api.models.list.ListModel;
import io.restassured.response.Response;

/**
 * Service for Trello List endpoints.
 */
public class ListService extends BaseService {

    // baseUrl already includes /1 → only /lists here
    private static final String LISTS_ENDPOINT = "/lists";

    public ListService(RequestFactory requestFactory) {
        super(requestFactory);
    }

    // ---------- CREATE ----------

    /** POST /lists?name=<name>&idBoard=<boardId> */
    public Response createList(String boardId, String name) {
        return requestFactory.authenticated()
                .queryParam("idBoard", boardId)
                .queryParam("name", name)
                .when()
                .post(LISTS_ENDPOINT);
    }

    public ListModel createListAsModel(String boardId, String name) {
        Response response = createList(boardId, name);
        return response.as(ListModel.class);
    }

    // ---------- GET ----------

    /** GET /lists/{id} */
    public Response getListById(String listId) {
        return requestFactory.authenticated()
                .pathParam("id", listId)
                .when()
                .get(LISTS_ENDPOINT + "/{id}");
    }

    public ListModel getListByIdAsModel(String listId) {
        Response response = getListById(listId);
        return response.as(ListModel.class);
    }

    // ---------- UPDATE NAME ----------

    /** PUT /lists/{id}?name=<newName> */
    public Response updateListName(String listId, String newName) {
        return requestFactory.authenticated()
                .pathParam("id", listId)
                .queryParam("name", newName)
                .when()
                .put(LISTS_ENDPOINT + "/{id}");
    }

    public ListModel updateListNameAsModel(String listId, String newName) {
        Response response = updateListName(listId, newName);
        return response.as(ListModel.class);
    }

    // ---------- CLOSE ----------

    /** PUT /lists/{id}/closed?value=true|false */
    public Response setListClosed(String listId, boolean closed) {
        return requestFactory.authenticated()
                .pathParam("id", listId)
                .queryParam("value", closed)
                .when()
                .put(LISTS_ENDPOINT + "/{id}/closed");
    }

    public ListModel setListClosedAsModel(String listId, boolean closed) {
        Response response = setListClosed(listId, closed);
        return response.as(ListModel.class);
    }
}