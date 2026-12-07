package gr.grnet.pccapi;

import gr.grnet.pccapi.dto.prefix.PrefixRequestDto;
import gr.grnet.pccapi.dto.prefix.PrefixResponseDto;
import gr.grnet.pccapi.dto.prefix.PrefixSummaryDto;
import gr.grnet.pccapi.repository.PrefixRepository;
import io.quarkus.test.common.QuarkusTestResource;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.junit.Assert.assertEquals;
import static org.wildfly.common.Assert.assertNotNull;

@QuarkusTest
@QuarkusTestResource(KeycloakComposeResource.class)
public class PublicEndpointTest extends KeycloakTest {
    @Inject
    PrefixRepository prefixRepository;

    @BeforeEach
    @Transactional
    void cleanDB() {
        prefixRepository.deleteAll();
    }

    @BeforeEach
    void setupAuthorization() {
        mockSuperAdmin();
    }


    @Test
    public void testGetPrefixSummary() {

        var created = createPrefix(
                validPrefixRequest("21.15124"));
        System.out.println("prefix name --" + created.name);
        var response = given().accept(ContentType.JSON)
                .get("/api/v1/public/prefixes/{prefix-id}/pisi-summary", created.getId())
                .then()
                .statusCode(200)
                .extract()
                .as(PrefixSummaryDto.class);

        assertEquals("21.15124", response.getPrefix());
        assertEquals("https://pisi.lab.pidconsortium.net/21.15124", response.getUrl());

        assertNotNull(response.getNumberOfSubnets());
        assertNotNull(response.getNumberOfIPAddresses());
        assertNotNull(response.getNumberOfPrimarySites());
        assertNotNull(response.getNumberOfSites());
        assertNotNull(response.getLastSuccessfullyCheckedAt());
    }

    private RequestSpecification authenticatedRequest() {

        return given()
                .header("Authorization", "Bearer " + adminToken)
                .pathParam("id", 1);
    }

    private PrefixResponseDto createPrefix(PrefixRequestDto requestBody) {

        return authenticatedRequest()
                .contentType(ContentType.JSON)
                .body(requestBody)
                .post("/api/v1/providers/{id}/prefixes", requestBody.providerId)
                .then()
                .statusCode(201)
                .extract()
                .as(PrefixResponseDto.class);
    }


    private PrefixRequestDto validPrefixRequest(String name) {

        return new PrefixRequestDto()
                .setName(name)
                .setOwner("someone")
                .setStatus(2)
                .setUsedBy("someone else")
                .setLookUpServiceTypeId(2)
                .setContractTypeId(5)
                .setDomainId(1)
                .setServiceName("NEWSERVICE")
                .setProviderId(1)
                .setResolvable(Boolean.TRUE)
                .setContactName("testname")
                .setContactEmail("test@test.com")
                .setContractEnd("2008-01-01");
    }

}

