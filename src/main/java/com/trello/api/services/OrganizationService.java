package com.trello.api.services;

import com.trello.api.core.BaseService;
import com.trello.api.core.RequestFactory;
import com.trello.api.models.organization.OrganizationModel;
import io.restassured.response.Response;

/**
 * Service for Trello Organization (Workspace) endpoints.
 *
 * Excel endpoints:
 *  - POST /1/organizations           → here: /organizations
 *  - GET  /1/organizations/{idOrName} → here: /organizations/{id}
 *  - PUT  /1/organizations/{id}
 *  - DELETE /1/organizations/{id}
 */
public class OrganizationService extends BaseService {

    private static final String ORGANIZATIONS_ENDPOINT = "/organizations";

    public OrganizationService(RequestFactory requestFactory) {
        super(requestFactory);
    }

    // ---------- CREATE ----------

    /**
     * Create organization with name + displayName.
     * POST /organizations?name=&displayName=
     */
    public Response createOrganization(String name, String displayName) {
        return requestFactory.authenticated()
                .queryParam("name", name)
                .queryParam("displayName", displayName)
                .when()
                .post(ORGANIZATIONS_ENDPOINT);
    }

    public OrganizationModel createOrganizationAsModel(String name, String displayName) {
        Response response = createOrganization(name, displayName);
        return response.as(OrganizationModel.class);
    }

    // ---------- GET ----------

    /**
     * Get organization by id or name.
     * GET /organizations/{idOrName}
     */
    public Response getOrganization(String idOrName) {
        return requestFactory.authenticated()
                .pathParam("id", idOrName)
                .when()
                .get(ORGANIZATIONS_ENDPOINT + "/{id}");
    }

    public OrganizationModel getOrganizationAsModel(String idOrName) {
        Response response = getOrganization(idOrName);
        return response.as(OrganizationModel.class);
    }

    // ---------- UPDATE ----------

    /**
     * Update organization displayName.
     * PUT /organizations/{id}?displayName=<newDisplayName>
     */
    public Response updateOrganizationDisplayName(String orgId, String newDisplayName) {
        return requestFactory.authenticated()
                .pathParam("id", orgId)
                .queryParam("displayName", newDisplayName)
                .when()
                .put(ORGANIZATIONS_ENDPOINT + "/{id}");
    }

    public OrganizationModel updateOrganizationDisplayNameAsModel(String orgId, String newDisplayName) {
        Response response = updateOrganizationDisplayName(orgId, newDisplayName);
        return response.as(OrganizationModel.class);
    }

    // ---------- DELETE ----------

    /**
     * DELETE /organizations/{id}
     */
    public Response deleteOrganization(String orgId) {
        return requestFactory.authenticated()
                .pathParam("id", orgId)
                .when()
                .delete(ORGANIZATIONS_ENDPOINT + "/{id}");
    }
}