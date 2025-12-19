package com.trello.api.tests.organizations;

import com.trello.api.models.organization.OrganizationModel;
import com.trello.api.tests.base.BaseApiTest;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import static org.testng.Assert.*;

/**
 * ORGANIZATION module tests – mapped from ORGANIZATION sheet.
 */
@Epic("Trello API")
@Feature("Organization")
public class OrganizationTests extends BaseApiTest {

    // ============================================================
    // ORGANIZATION_001 – Create organization with valid name and displayName (Positive, High)
    // ============================================================
    @Test(description = "ORGANIZATION_001 - Create organization with valid name and displayName")
    @Story("ORGANIZATION_001 - Create organization with valid name and displayName")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that an organization (workspace) can be created with valid data.")
    public void ORGANIZATION_001_createOrganizationWithValidData() {

        String displayName = "API Workspace";
        String name = "apiworkspace" + System.currentTimeMillis(); // url-safe unique name

        Response response = organizationService.createOrganization(name, displayName);

        assertEquals(response.statusCode(), 200,
                "Status code should be 200 when creating organization with valid data.");

        OrganizationModel org = response.as(OrganizationModel.class);

        assertNotNull(org.getId(), "Organization id should not be null.");
        assertEquals(org.getName(), name, "Organization name should match input.");
        assertEquals(org.getDisplayName(), displayName, "Organization displayName should match input.");
    }

    // ============================================================
    // ORGANIZATION_002 – Create organization with duplicate name (Negative, Medium)
    // ============================================================
    @Test(description = "ORGANIZATION_002 - Create organization with duplicate name")
    @Story("ORGANIZATION_002 - Create organization with duplicate name")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify that creating an organization with a duplicate name is not allowed.")
    public void ORGANIZATION_002_createOrganizationWithDuplicateNameNotAllowed() {

        String displayName = "API Workspace Duplicate";
        String baseName = "duplicate-org-" + System.currentTimeMillis();

        OrganizationModel existingOrg =
                organizationService.createOrganizationAsModel(baseName, displayName);
        assertNotNull(existingOrg.getId(), "Precondition: existing org id should not be null.");

        Response response = organizationService.createOrganization(baseName, "Some Other DisplayName");

        int status = response.statusCode();
        assertTrue(status == 400 || status == 409 || status == 422,
                "Expected 400 (or similar) when creating org with duplicate name, but was " + status);

        String body = response.getBody().asString();
        assertNotNull(body, "Error body should not be null for duplicate org name.");
    }

    // ============================================================
    // ORGANIZATION_003 – Create organization with invalid name format (Negative, High)
    // ============================================================
    @Test(description = "ORGANIZATION_003 - Create organization with invalid name format")
    @Story("ORGANIZATION_003 - Create organization with invalid name format")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that creating an organization with invalid name format (not URL-safe) fails.")
    public void ORGANIZATION_003_createOrganizationWithInvalidNameFormatNotAllowed() {

        String displayName = "API Invalid Name Org";

        String invalidName = "";

        Response response = organizationService.createOrganization(invalidName, displayName);

        int status = response.statusCode();
        assertEquals(status, 400,
                "Expected 400 for invalid organization name format. " +
                        "If Trello uses another documented code, adjust accordingly.");

        String body = response.getBody().asString();
        assertNotNull(body, "Error body should not be null for invalid name format.");

        OrganizationModel org = response.as(OrganizationModel.class);
        assertTrue(org.getId() == null || org.getId().isEmpty(),
                "No valid organization id should be returned for invalid name.");
    }

    // ============================================================
    // ORGANIZATION_004 – Get organization by valid id or name (Positive, High)
    // ============================================================
    @Test(description = "ORGANIZATION_004 - Get organization by valid id or name")
    @Story("ORGANIZATION_004 - Get organization by valid id or name")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that an existing organization can be retrieved using its id or name.")
    public void ORGANIZATION_004_getOrganizationByValidId() {

        String displayName = "Org Get Test";
        String name = "org-get-" + System.currentTimeMillis();

        OrganizationModel created =
                organizationService.createOrganizationAsModel(name, displayName);
        assertNotNull(created.getId(), "Precondition: org id should not be null.");

        Response getById = organizationService.getOrganization(created.getId());
        assertEquals(getById.statusCode(), 200,
                "Status code should be 200 when retrieving org by valid id.");

        OrganizationModel fetchedById = getById.as(OrganizationModel.class);
        assertEquals(fetchedById.getId(), created.getId());
        assertEquals(fetchedById.getDisplayName(), displayName);

    }

    // ============================================================
    // ORGANIZATION_005 – Get organization with invalid id (Negative, Medium)
    // ============================================================
    @Test(description = "ORGANIZATION_005 - Get organization with invalid id")
    @Story("ORGANIZATION_005 - Get organization with invalid id")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify that retrieving organization with invalid id returns not found / error.")
    public void ORGANIZATION_005_getOrganizationWithInvalidIdNotFound() {

        String invalidOrgId = "invalidOrg123";

        Response response = organizationService.getOrganization(invalidOrgId);

        int status = response.statusCode();
        assertTrue(status == 400 || status == 404,
                "Expected 400 or 404 when retrieving org with invalid id, but was " + status);

        String body = response.getBody().asString();
        assertNotNull(body, "Error body should not be null for invalid org id.");
    }

    // ============================================================
    // ORGANIZATION_006 – Update organization displayName with valid id (Positive, Medium)
    // ============================================================
    @Test(description = "ORGANIZATION_006 - Update organization displayName with valid id")
    @Story("ORGANIZATION_006 - Update organization displayName with valid id")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify that an existing organization's displayName can be updated.")
    public void ORGANIZATION_006_updateOrganizationDisplayNameWithValidId() {

        String originalDisplayName = "Org DisplayName Original";
        String name = "org-update-" + System.currentTimeMillis();

        OrganizationModel created =
                organizationService.createOrganizationAsModel(name, originalDisplayName);
        assertNotNull(created.getId(), "Precondition: org id should not be null.");

        String newDisplayName = "Org DisplayName Updated";
        Response updateResponse =
                organizationService.updateOrganizationDisplayName(created.getId(), newDisplayName);

        assertEquals(updateResponse.statusCode(), 200,
                "Status code should be 200 when updating organization displayName.");

        OrganizationModel updated = updateResponse.as(OrganizationModel.class);
        assertEquals(updated.getId(), created.getId(),
                "Org id should remain the same after update.");
        assertEquals(updated.getDisplayName(), newDisplayName,
                "displayName should be updated to the new value.");

        Response getResponse = organizationService.getOrganization(created.getId());
        assertEquals(getResponse.statusCode(), 200);

        OrganizationModel fetched = getResponse.as(OrganizationModel.class);
        assertEquals(fetched.getDisplayName(), newDisplayName,
                "Fetched org displayName should reflect the updated value.");
    }

    // ============================================================
    // ORGANIZATION_007 – Delete organization with valid id (Positive, High)
    // ============================================================
    @Test(description = "ORGANIZATION_007 - Delete organization with valid id")
    @Story("ORGANIZATION_007 - Delete organization with valid id")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that an organization can be deleted (or deactivated) with a valid id.")
    public void ORGANIZATION_007_deleteOrganizationWithValidId() {

        String displayName = "Org To Delete";
        String name = "org-delete-" + System.currentTimeMillis();

        OrganizationModel created =
                organizationService.createOrganizationAsModel(name, displayName);
        assertNotNull(created.getId(), "Precondition: org id should not be null.");

        Response deleteResponse = organizationService.deleteOrganization(created.getId());

        int deleteStatus = deleteResponse.statusCode();
        assertTrue(deleteStatus == 200 || deleteStatus == 204,
                "Expected 200 or 204 when deleting existing organization, but was " + deleteStatus);

        Response getResponse = organizationService.getOrganization(created.getId());
        int getStatus = getResponse.statusCode();
        assertTrue(getStatus == 400 || getStatus == 404,
                "After delete, expected 400 or 404 when fetching organization, but was " + getStatus);
    }

    // ============================================================
    // ORGANIZATION_008 – Delete organization with invalid id (Negative, Medium)
    // ============================================================
    @Test(description = "ORGANIZATION_008 - Delete organization with invalid id")
    @Story("ORGANIZATION_008 - Delete organization with invalid id")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify that deleting an organization with invalid id returns an error.")
    public void ORGANIZATION_008_deleteOrganizationWithInvalidIdNotAllowed() {

        String invalidOrgId = "invalidOrg123";

        Response response = organizationService.deleteOrganization(invalidOrgId);

        int status = response.statusCode();
        assertTrue(status == 400 || status == 404,
                "Expected 400 or 404 when deleting org with invalid id, but was " + status);

        String body = response.getBody().asString();
        assertNotNull(body, "Error body should not be null for invalid org delete.");
    }
}