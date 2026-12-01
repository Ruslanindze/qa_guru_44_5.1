package qa.guru.tests.wd.hub;

import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import qa.guru.config.AuthType;
import qa.guru.config.BaseTest;
import qa.guru.config.SpecFactory;

import static io.restassured.RestAssured.baseURI;
import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.equalTo;
import static qa.guru.config.SpecFactory.CFG;

@DisplayName("GET /wd/hub/status")
public class GetStatusTest extends BaseTest {
    private static final String STATUS_ENDPOINT = "/wd/hub/status";
    private final RequestSpecification specification = SpecFactory.getSpec(baseURI, AuthType.BASIC);

    @Nested
    @DisplayName("Позитивный тест")
    class Positive {

        @Test
        @DisplayName("в ответе код 200 и корректный тип ответа")
        void shouldReturn200AndJsonRs() {
            given()
                    .log().all()
                    .spec(specification)
                    .when()
                    .get(STATUS_ENDPOINT)
                    .then()
                    .log().all()
                    .statusCode(200)
                    .contentType(ContentType.JSON);
        }

        @Test
        @DisplayName("корректное сообщение")
        void shouldReturn200AndCorrectMessage() {
            given()
                    .log().all()
                    .spec(specification)
                    .when()
                    .get(STATUS_ENDPOINT)
                    .then()
                    .log().all()
                    .statusCode(200)
                    .body("$.value.message", equalTo("Selenoid HEAD built at unknown"));
        }


        @Test
        @DisplayName("селеноид готов")
        void shouldReturn200AndReadyTrue() {
            given()
                    .log().all()
                    .spec(specification)
                    .when()
                    .get(STATUS_ENDPOINT)
                    .then()
                    .log().all()
                    .statusCode(200)
                    .body("value.ready", equalTo(true));
        }

        @Test
        @DisplayName("корректная схема ответа")
        void shouldReturnCorrectShemaRs() {
            given()
                    .log().all()
                    .spec(specification)
                    .when()
                    .get(STATUS_ENDPOINT)
                    .then()
                    .log().all()
                    .statusCode(200)
                    .body(matchesJsonSchemaInClasspath("schemas/wd_hub_status.json"));
        }
    }

    @Nested
    @DisplayName("Негативный тест")
    class Negative {
        @Test
        @DisplayName("в ответе код 401 - некорректный пароль")
        void shouldReturn401WithBadPassword() {
            given()
                    .log().all()
                    .auth().preemptive().basic(CFG.selenoidUser(), "bad_pass") // некорректный пароль
                    .when()
                    .get(STATUS_ENDPOINT)
                    .then()
                    .log().all()
                    .statusCode(401);
        }

        @Test
        @DisplayName("в ответе код 401 - некорректный юзер")
        void shouldReturn401WithBadUser() {
            given()
                    .log().all()
                    .auth().preemptive().basic("bad_user", CFG.selenoidPass()) // некорректный логин
                    .when()
                    .get(STATUS_ENDPOINT)
                    .then()
                    .log().all()
                    .statusCode(401);
        }

        @Test
        @DisplayName("в ответе код 401 - без авторизации")
        void shouldReturn401WithoutAuth() {
            given()
                    .log().all()
                    .when()
                    .get(STATUS_ENDPOINT)
                    .then()
                    .log().all()
                    .statusCode(401);
        }

        @Test
        @DisplayName("в ответе код 404 - некорректный URI")
        void shouldReturn404WithBadURI() {
            given()
                    .log().all()
                    .spec(specification)
                    .when()
                    .get("bad/status")
                    .then()
                    .log().all()
                    .statusCode(404);
        }
    }
}
