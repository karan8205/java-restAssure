package com.api.framework.stepdefinitions;

import com.api.framework.utils.ConfigReader;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.junit.Assert;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.cucumber.datatable.DataTable;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

public class GenericSteps {

    private RequestSpecification requestSpec;
    private Response response;
    private Map<String, Object> payload = new HashMap<>();

    @Given("^set the URL '([^']*)'$")
    public void set_the_base_url(String configKey) {
        String url = ConfigReader.getProperty(configKey);
        if (requestSpec == null) {
            requestSpec = RestAssured.given();
        }
        requestSpec.baseUri(url);
    }

    @Given("^Set header '([^']*)' and '([^']*)'$")
    public void set_header_key_and_value(String key, String value) {
        if (requestSpec == null) {
            requestSpec = RestAssured.given();
        }
        requestSpec.header(key, value);
    }

    @Given("I prepare payload {string} with data:")
    public void i_prepare_payload_using_pojo_with_data(String pojoName, DataTable dataTable) {
        Map<String, String> data = dataTable.asMap(String.class, String.class);
        Object pojo = mapDataToPojo(pojoName, data);
        setPayload(pojo);
    }

    @Given("I prepare payload {string} from file {string}")
    public void i_prepare_payload_from_file(String pojoName, String fileName) throws IOException {
        File file = new File("src/test/resources/data/" + fileName);
        ObjectMapper objectMapper = new ObjectMapper();

        Class<?> clazz = getPojoClass(pojoName);
        Object pojo = objectMapper.readValue(file, clazz);

        setPayload(pojo);
    }

    private void setPayload(Object pojo) {
        if (requestSpec == null) {
            requestSpec = RestAssured.given();
        }
        requestSpec.body(pojo);
    }

    private Class<?> getPojoClass(String pojoName) {
        switch (pojoName) {
            case "User":
                return com.api.framework.pojo.User.class;
            case "Post":
                return com.api.framework.pojo.Post.class;
            default:
                throw new IllegalArgumentException("Unknown POJO: " + pojoName);
        }
    }

    private Object mapDataToPojo(String pojoName, Map<String, String> data) {
        ObjectMapper objectMapper = new ObjectMapper();
        return objectMapper.convertValue(data, getPojoClass(pojoName));
    }

    @Given("I prepare payload from template {string} with data:")
    public void i_prepare_payload_from_template_with_data(String fileName, DataTable dataTable)
            throws IOException {
        Path path = Paths.get("src/test/resources/data/" + fileName);
        String initialJson = Files.readString(path); // Read file as String

        Map<String, String> data = dataTable.asMap(String.class, String.class);

        // Replace placeholders
        for (Map.Entry<String, String> entry : data.entrySet()) {
            String placeholder = "${" + entry.getKey() + "}";
            initialJson = initialJson.replace(placeholder, entry.getValue());
        }

        if (requestSpec == null) {
            requestSpec = RestAssured.given();
        }
        // Pass the modified JSON string as the body
        requestSpec.body(initialJson);
    }

    // Keeping existing methods for backward compatibility or removal if you prefer,
    // but focusing on the requested changes.

    @When("^i send the '([^']*)' request endpoint '([^']*)'$")
    public void i_send_the_request_endpoint(String method, String endpoint) {
        if (requestSpec == null) {
            requestSpec = RestAssured.given();
        }

        // Attach payload if exists and method supports body
        if (!payload.isEmpty() && (method.equalsIgnoreCase("POST") || method.equalsIgnoreCase("PUT"))) {
            requestSpec.body(payload);
        }

        // Ensure relaxed HTTPS just in case
        requestSpec.relaxedHTTPSValidation();

        switch (method.toUpperCase()) {
            case "POST":
                response = requestSpec.when().post(endpoint);
                break;
            case "GET":
                response = requestSpec.when().get(endpoint);
                break;
            case "PUT":
                response = requestSpec.when().put(endpoint);
                break;
            case "DELETE":
                response = requestSpec.when().delete(endpoint);
                break;
            default:
                throw new IllegalArgumentException("Invalid method: " + method);
        }
    }

    @Then("^validate the Status code '([^']*)'$")
    public void validate_the_status_code(String statusCode) {
        int expectedCode = Integer.parseInt(statusCode);
        System.out.println("Response Status: " + response.getStatusCode());
        System.out.println("Response Body: " + response.getBody().asString());
        Assert.assertEquals(expectedCode, response.getStatusCode());
    }

    @And("^validate response data '([^']*)' with '([^']*)'$")
    public void validate_response_data_with(String key, String expectedValue) {
        String actualValue = response.jsonPath().getString(key);
        Assert.assertEquals(expectedValue, actualValue);
    }

    @Then("validate response against {string} POJO with data:")
    public void validate_response_against_pojo_with_data(String pojoName, DataTable dataTable) {
        Class<?> clazz = getPojoClass(pojoName);

        // Deserialize response to POJO
        Object responsePojo = response.as(clazz);

        // Validate fields using reflection or Jackson conversion
        ObjectMapper objectMapper = new ObjectMapper();
        Map<String, Object> actualMap = objectMapper.convertValue(responsePojo,
                new TypeReference<Map<String, Object>>() {
                });

        Map<String, String> expectedMap = dataTable.asMap(String.class, String.class);

        for (Map.Entry<String, String> entry : expectedMap.entrySet()) {
            String key = entry.getKey();
            String expectedVal = entry.getValue();
            Object actualValObj = actualMap.get(key);

            String actualVal = actualValObj != null ? String.valueOf(actualValObj) : null;

            Assert.assertEquals("Validation failed for field: " + key, expectedVal, actualVal);
        }
    }
}
