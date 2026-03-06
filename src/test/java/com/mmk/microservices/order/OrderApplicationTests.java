package com.mmk.microservices.order;

import io.restassured.RestAssured;
import org.apache.http.HttpStatus;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.cloud.contract.wiremock.AutoConfigureWireMock;
import org.springframework.context.annotation.Import;
import org.testcontainers.containers.MySQLContainer;

import static org.hamcrest.MatcherAssert.assertThat;
import static stubs.InventoryClientStub.stubInventoryCall;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWireMock(port = 0)
class OrderApplicationTests {

//    1)mockito
//    2)wiremock

    @ServiceConnection
    static MySQLContainer mySQLContainer = new MySQLContainer<>("mysql:8.3.0")
            .withDatabaseName("order_service")
            .withUsername("root")
            .withPassword("mysql");

    @LocalServerPort
    private int port;

    @BeforeEach
    void setUp() {
        RestAssured.baseURI = "http://localhost";
        RestAssured.port = this.port;
    }

    static {
        mySQLContainer.start();
    }

    @Test
    void shouldCreateProduct() {

        String requestBody = """
                {
                    "skuCode": "iphone15",
                    "price": 77.95,
                    "quantity": 4,
                    "email": "manojam79@yahoo.com"
                }
                """;

        stubInventoryCall("iphone15", 4);

        String respString = RestAssured.given().contentType("application/json")
                .body(requestBody)
                .when()
                .post("api/order")
                .then()
                .statusCode(HttpStatus.SC_CREATED).extract()
                .body().asString();

        assertThat(respString, Matchers.is("Order placed successfully!"));
    }

}
