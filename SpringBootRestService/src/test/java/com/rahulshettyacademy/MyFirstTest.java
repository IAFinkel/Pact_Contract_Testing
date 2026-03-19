package com.rahulshettyacademy;

import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rahulshettyacademy.controller.LibraryController;
import com.rahulshettyacademy.controller.ProductsPrices;
import com.rahulshettyacademy.controller.SpecificProduct;

import au.com.dius.pact.consumer.MockServer;
import au.com.dius.pact.consumer.dsl.PactDslJsonArray;
import au.com.dius.pact.consumer.dsl.PactDslJsonBody;
import au.com.dius.pact.consumer.dsl.PactDslWithProvider;
import au.com.dius.pact.consumer.junit5.PactConsumerTestExt;
import au.com.dius.pact.consumer.junit5.PactTestFor;
import au.com.dius.pact.core.model.RequestResponsePact;
import au.com.dius.pact.core.model.annotations.Pact;

@SpringBootTest
@ExtendWith(PactConsumerTestExt.class)
@PactTestFor(providerName = "CoursesCatalogue")

public class MyFirstTest {
    // spring boot tool to create objects:
    @Autowired
    private LibraryController libraryController;

    // Set up the Mock server logic

    // @Pact(consumer = "BooksCatalogue")
    // public RequestResponsePact allCourseDetails(PactDslWithProvider builder) {
    // return builder
    // .given("courses exists")
    // .uponReceiving("getting all courses details")
    // .path("/allCourseDetails")
    // .willRespondWith()
    // .status(200)
    // .body(PactDslJsonArray.arrayMinLike(2)
    // .stringType("course_name")
    // .stringType("id")
    // .integerType("price", 25)
    // .stringType("category").closeObject())
    // .toPact();
    // }

    // option 2 - if we need to validate Only the specific fields
    @Pact(consumer = "BooksCatalogue")
    public RequestResponsePact allCourseDetailsPriceCheck(PactDslWithProvider builder) {
        return builder
                .given("courses exists")
                .uponReceiving("getting all courses details")
                .path("/allCourseDetails")
                .willRespondWith()
                .status(200)
                .body(PactDslJsonArray.arrayMinLike(2)
                        .integerType("price", 25)
                        .closeObject())
                .toPact();
    }

    @Pact(consumer = "BooksCatalogue")
    public RequestResponsePact getCoursesByName(PactDslWithProvider builder) {
        return builder
                .given("Course Appium exists")
                .uponReceiving("getting Appium course details")
                .path("/getCourseByName/Appium")
                .willRespondWith()
                .status(200)
                .body(new PactDslJsonBody()
                        .integerType("price", 44)
                        .stringType("category", "mobile"))
                .toPact();
    }

    @Pact(consumer = "BooksCatalogue")
    public RequestResponsePact getCoursesByNameNotExist(PactDslWithProvider builder) {
        return builder
                .given("Course Appium not exists")
                .uponReceiving("Appium course details not exist")
                .path("/getCourseByName/Appium")
                .willRespondWith()
                .status(404)
                .toPact();
    }

    @Test
    @PactTestFor(pactMethod = "allCourseDetailsPriceCheck")
    public void testAllProductSum(MockServer mockServer) throws JsonMappingException, JsonProcessingException {

        String expectedJson = "{\"booksPrice\":250,\"coursesPrice\":50}";

        libraryController.setBaseUrl(mockServer.getUrl());
        ProductsPrices productPrices = libraryController.getProductPrices();
        ObjectMapper obj = new ObjectMapper();
        String json = obj.writeValueAsString(productPrices);

        Assertions.assertEquals(expectedJson, json);
    }

    @Test
    @PactTestFor(pactMethod = "getCoursesByName")

    public void specificProduct(MockServer mockServer) throws JsonMappingException, JsonProcessingException {
        String expectedJson = "{\"product\":{\"book_name\":\"Appium\",\"id\":\"ttefs36\",\"isbn\":\"ttefs\",\"aisle\":36,\"author\":\"Shetty\"},\"price\":44,\"category\":\"mobile\"}";

        libraryController.setBaseUrl(mockServer.getUrl());
        SpecificProduct specificProduct = libraryController.getProductFullDetails("Appium");
        ObjectMapper obj = new ObjectMapper();
        String json = obj.writeValueAsString(specificProduct);

        Assertions.assertEquals(expectedJson, json);
    }

    @Test
    @PactTestFor(pactMethod = "getCoursesByNameNotExist")

    public void specificProductNotExist(MockServer mockServer) throws JsonMappingException, JsonProcessingException {
        String expectedJson = "{\"product\":{\"book_name\":\"Appium\",\"id\":\"ttefs36\",\"isbn\":\"ttefs\",\"aisle\":36,\"author\":\"Shetty\"},\"msg\":\"AppiumCategory and price details are not available at this time\"}";

        libraryController.setBaseUrl(mockServer.getUrl());
        SpecificProduct specificProduct = libraryController.getProductFullDetails("Appium");
        ObjectMapper obj = new ObjectMapper();
        String json = obj.writeValueAsString(specificProduct);

        Assertions.assertEquals(expectedJson, json);

    }

}