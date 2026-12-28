
package si.prodriver.api;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;

@QuarkusTest
class UporabnikVirTest {

    @Test
    void neobstojecUporabnikVrne404() {

        UUID neobstojecId = UUID.randomUUID();

        given()
            .when()
                .get("/uporabnik/{uporabnikId}", neobstojecId)
            .then()
                .statusCode(404);
    }

    @Test
    void registracijaUporabnikaVrne201() {

        String email = "test-" + UUID.randomUUID() + "@example.com";

        Map<String, String> uporabnik = Map.of(
            "ime", "Test Uporabnik",
            "email", email,
            "geslo", "VarnoGeslo123"
        );

        given()
            .contentType(ContentType.JSON)
            .body(uporabnik)
        .when()
            .post("/uporabnik")
        .then()
            .statusCode(201)
            .body("id", notNullValue())
            .body("ime", equalTo("Test Uporabnik"))
            .body("email", equalTo(email))
            .body("$", not(hasKey("geslo")));
    }


    @Test
    void podvojenEmailVrne409() {

        String email = "duplicate-" + UUID.randomUUID() + "@example.com";

        Map<String, String> uporabnik = Map.of(
            "ime", "Test Uporabnik",
            "email", email,
            "geslo", "VarnoGeslo123"
        );

        // prva registracija mora uspeti
        given()
            .contentType(ContentType.JSON)
            .body(uporabnik)
        .when()
            .post("/uporabnik")
        .then()
            .statusCode(201);

        // druga registracija z istim naslovom mora vrniti 409
        given()
            .contentType(ContentType.JSON)
            .body(uporabnik)
        .when()
            .post("/uporabnik")
        .then()
            .statusCode(409)
            .body("status", equalTo(409))
            .body("napaka", equalTo("Podatek je že zaseden"))
            .body("sporocilo", containsString("že obstaja"));
    }

    @Test
    void neveljavenEmailVrne400() {
        Map<String, String> uporabnik = Map.of(
            "ime", "Test Uporabnik",
            "email", "to-ni-email",
            "geslo", "VarnoGeslo123"
        );

        given()
            .contentType(ContentType.JSON)
            .body(uporabnik)
        .when()
            .post("/uporabnik")
        .then()
            .statusCode(400);
    }

    @Test
    void prekratkoGesloVrne400() {
        Map<String, String> uporabnik = Map.of(
            "ime", "Test Uporabnik",
            "email", "short-password-" + UUID.randomUUID() + "@example.com",
            "geslo", "abc"
        );

        given()
            .contentType(ContentType.JSON)
            .body(uporabnik)
        .when()
            .post("/uporabnik")
        .then()
            .statusCode(400);
    }

    @Test
    void praznoImeVrne400() {
        Map<String, String> uporabnik = Map.of(
            "ime", "",
            "email", "empty-name-" + UUID.randomUUID() + "@example.com",
            "geslo", "VarnoGeslo123"
        );

        given()
            .contentType(ContentType.JSON)
            .body(uporabnik)
        .when()
            .post("/uporabnik")
        .then()
            .statusCode(400);
    }
}
