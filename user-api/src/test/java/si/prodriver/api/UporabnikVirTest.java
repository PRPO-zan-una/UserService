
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

    // TESTI ZA REGISTRACIJO UPORABNIKA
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

    // TESTI ZA PRIJAVO UPORABNIKA
    @Test
    void uspesnaPrijavaVrne200() {
        String email = "login-" + UUID.randomUUID() + "@example.com";
        String geslo = "VarnoGeslo123";

        Map<String, String> uporabnik = Map.of(
            "ime", "Test Uporabnik",
            "email", email,
            "geslo", geslo
        );

        given()
            .contentType(ContentType.JSON)
            .body(uporabnik)
        .when()
            .post("/uporabnik")
        .then()
            .statusCode(201);

        Map<String, String> prijava = Map.of(
            "email", email,
            "geslo", geslo
        );

        given()
            .contentType(ContentType.JSON)
            .body(prijava)
        .when()
            .post("/prijava")
        .then()
            .statusCode(200)
            .body("uporabnik.id", notNullValue())
            .body("uporabnik.ime", equalTo("Test Uporabnik"))
            .body("uporabnik.email", equalTo(email))
            .body("uporabnik.geslo", nullValue());
    }

    @Test
    void napacnoGesloVrne401() {
        String email = "wrong-password-" + UUID.randomUUID() + "@example.com";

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
            .statusCode(201);

        Map<String, String> prijava = Map.of(
            "email", email,
            "geslo", "NapacnoGeslo123"
        );

        given()
            .contentType(ContentType.JSON)
            .body(prijava)
        .when()
            .post("/prijava")
        .then()
            .statusCode(401)
            .body("status", equalTo(401))
            .body("napaka", equalTo("Napačna prijava"));
    }

    @Test
    void neobstojecEmailVrne401() {
        Map<String, String> prijava = Map.of(
            "email", "neobstojec-" + UUID.randomUUID() + "@example.com",
            "geslo", "VarnoGeslo123"
        );

        given()
            .contentType(ContentType.JSON)
            .body(prijava)
        .when()
            .post("/prijava")
        .then()
            .statusCode(401)
            .body("status", equalTo(401))
            .body("napaka", equalTo("Napačna prijava"));
    }

    // PRIDOBIVANJE AVTOMOBILOV UPORABNIKA
    @Test
    void uporabnikBrezAvtomobilovVrnePrazenSeznam() {
        String email = "no-cars-" + UUID.randomUUID() + "@example.com";

        Map<String, String> uporabnik = Map.of(
            "ime", "Test Uporabnik",
            "email", email,
            "geslo", "VarnoGeslo123"
        );

        String uporabnikId =
            given()
                .contentType(ContentType.JSON)
                .body(uporabnik)
            .when()
                .post("/uporabnik")
            .then()
                .statusCode(201)
                .extract()
                .path("id");

        given()
        .when()
            .get("/uporabnik/{uporabnikId}/avto", uporabnikId)
        .then()
            .statusCode(200)
            .body("$", hasSize(0));
    }

    @Test
    void neobstojecUporabnikPriPridobivanjuAvtomobilovVrne404() {
        UUID neobstojecId = UUID.randomUUID();

        given()
        .when()
            .get("/uporabnik/{uporabnikId}/avto", neobstojecId)
        .then()
            .statusCode(404);
    }

    // DODAJANJE AVTOMOBILOV
    @Test
    void uspesnoDodajanjeAvtomobilaVrne201() {
        String email = "car-" + UUID.randomUUID() + "@example.com";

        Map<String, String> uporabnik = Map.of(
            "ime", "Test Uporabnik",
            "email", email,
            "geslo", "VarnoGeslo123"
        );

        String uporabnikId =
            given()
                .contentType(ContentType.JSON)
                .body(uporabnik)
            .when()
                .post("/uporabnik")
            .then()
                .statusCode(201)
                .extract()
                .path("id");

        Map<String, Object> avto = Map.of(
            "znamka", "Volkswagen",
            "model", "Golf",
            "letnik", 2020,
            "registrska", "LJ AB-123",
            "naprava", "OBD-DEVICE-001"
        );

        String avtoId =
            given()
                .contentType(ContentType.JSON)
                .body(avto)
            .when()
                .post("/uporabnik/{uporabnikId}/avto", uporabnikId)
            .then()
                .statusCode(201)
                .body("id", notNullValue())
                .body("znamka", equalTo("Volkswagen"))
                .body("model", equalTo("Golf"))
                .body("letnik", equalTo(2020))
                .body("registrska", equalTo("LJ AB-123"))
                .body("naprava", equalTo("OBD-DEVICE-001"))
                .extract()
                .path("id");

        given()
        .when()
            .get("/uporabnik/{uporabnikId}/avto", uporabnikId)
        .then()
            .statusCode(200)
            .body("id", hasItem(avtoId))
            .body("size()", equalTo(1));
    }

    @Test
    void dodajanjeAvtomobilaNeobstojecemuUporabnikuVrne404() {
        UUID neobstojecId = UUID.randomUUID();

        Map<String, Object> avto = Map.of(
            "znamka", "Volkswagen",
            "model", "Golf",
            "letnik", 2020
        );

        given()
            .contentType(ContentType.JSON)
            .body(avto)
        .when()
            .post("/uporabnik/{uporabnikId}/avto", neobstojecId)
        .then()
            .statusCode(404);
    }

    @Test
    void dodajanjeAvtomobilaBrezZnamkeVrne400() {
        String email = "no-brand-" + UUID.randomUUID() + "@example.com";

        Map<String, String> uporabnik = Map.of(
            "ime", "Test Uporabnik",
            "email", email,
            "geslo", "VarnoGeslo123"
        );

        String uporabnikId =
            given()
                .contentType(ContentType.JSON)
                .body(uporabnik)
            .when()
                .post("/uporabnik")
            .then()
                .statusCode(201)
                .extract()
                .path("id");

        Map<String, Object> avto = Map.of(
            "model", "Golf",
            "letnik", 2020
        );

        given()
            .contentType(ContentType.JSON)
            .body(avto)
        .when()
            .post("/uporabnik/{uporabnikId}/avto", uporabnikId)
        .then()
            .statusCode(400);
    }

    @Test
    void dodajanjeAvtomobilaZLetnikomVprihodnostiVrne400() {
        String email = "future-year-" + UUID.randomUUID() + "@example.com";

        Map<String, String> uporabnik = Map.of(
            "ime", "Test Uporabnik",
            "email", email,
            "geslo", "VarnoGeslo123"
        );

        String uporabnikId =
            given()
                .contentType(ContentType.JSON)
                .body(uporabnik)
            .when()
                .post("/uporabnik")
            .then()
                .statusCode(201)
                .extract()
                .path("id");

        Map<String, Object> avto = Map.of(
            "znamka", "Volkswagen",
            "model", "Golf",
            "letnik", 2100
        );

        given()
            .contentType(ContentType.JSON)
            .body(avto)
        .when()
            .post("/uporabnik/{uporabnikId}/avto", uporabnikId)
        .then()
            .statusCode(400);
    }

    // POSODABLJANJE AVTOMOBILA
    @Test
    void uspesnoPosodabljanjeAvtomobilaVrne200() {
        String email = "posodobitev" + UUID.randomUUID() + "@test.si";

        String uporabnikId = given()
                .contentType(ContentType.JSON)
                .body(Map.of(
                        "ime", "Test Uporabnik",
                        "email", email,
                        "geslo", "TestGeslo123"
                ))
                .when()
                .post("/uporabnik")
                .then()
                .statusCode(201)
                .extract()
                .path("id");

        String avtoId = given()
                .contentType(ContentType.JSON)
                .body(Map.of(
                        "znamka", "Volkswagen",
                        "model", "Golf",
                        "letnik", 2020
                ))
                .when()
                .post("/uporabnik/" + uporabnikId + "/avto")
                .then()
                .statusCode(201)
                .extract()
                .path("id");

        given()
                .contentType(ContentType.JSON)
                .body(Map.of(
                        "znamka", "BMW",
                        "model", "320d",
                        "letnik", 2022
                ))
                .when()
                .put("/uporabnik/" + uporabnikId + "/avto/" + avtoId)
                .then()
                .statusCode(200)
                .body("znamka", is("BMW"))
                .body("model", is("320d"))
                .body("letnik", is(2022));
    }

    @Test
    void posodabljanjeNeobstojecegaAvtomobilaVrne404() {
        String email = "neobstojecavto" + UUID.randomUUID() + "@test.si";

        String uporabnikId = given()
                .contentType(ContentType.JSON)
                .body(Map.of(
                        "ime", "Test Uporabnik",
                        "email", email,
                        "geslo", "TestGeslo123"
                ))
                .when()
                .post("/uporabnik")
                .then()
                .statusCode(201)
                .extract()
                .path("id");

        given()
                .contentType(ContentType.JSON)
                .body(Map.of(
                        "znamka", "BMW",
                        "model", "320d",
                        "letnik", 2022
                ))
                .when()
                .put("/uporabnik/" + uporabnikId + "/avto/" + UUID.randomUUID())
                .then()
                .statusCode(404);
    }

    @Test
    void posodabljanjeAvtomobilaDrugegaUporabnikaVrne404() {
        String email1 = "lastnik1" + UUID.randomUUID() + "@test.si";
        String email2 = "lastnik2" + UUID.randomUUID() + "@test.si";

        String uporabnik1 = given()
                .contentType(ContentType.JSON)
                .body(Map.of(
                        "ime", "Prvi Uporabnik",
                        "email", email1,
                        "geslo", "TestGeslo123"
                ))
                .when()
                .post("/uporabnik")
                .then()
                .statusCode(201)
                .extract()
                .path("id");

        String uporabnik2 = given()
                .contentType(ContentType.JSON)
                .body(Map.of(
                        "ime", "Drugi Uporabnik",
                        "email", email2,
                        "geslo", "TestGeslo123"
                ))
                .when()
                .post("/uporabnik")
                .then()
                .statusCode(201)
                .extract()
                .path("id");

        String avtoId = given()
                .contentType(ContentType.JSON)
                .body(Map.of(
                        "znamka", "Volkswagen",
                        "model", "Golf",
                        "letnik", 2020
                ))
                .when()
                .post("/uporabnik/" + uporabnik1 + "/avto")
                .then()
                .statusCode(201)
                .extract()
                .path("id");

        given()
                .contentType(ContentType.JSON)
                .body(Map.of(
                        "znamka", "BMW",
                        "model", "320d",
                        "letnik", 2022
                ))
                .when()
                .put("/uporabnik/" + uporabnik2 + "/avto/" + avtoId)
                .then()
                .statusCode(404);
    }

    @Test
    void posodabljanjeAvtomobilaZLetnikomVPrihodnostiVrne400() {
        String email = "neveljavenletnik" + UUID.randomUUID() + "@test.si";

        String uporabnikId = given()
                .contentType(ContentType.JSON)
                .body(Map.of(
                        "ime", "Test Uporabnik",
                        "email", email,
                        "geslo", "TestGeslo123"
                ))
                .when()
                .post("/uporabnik")
                .then()
                .statusCode(201)
                .extract()
                .path("id");

        String avtoId = given()
                .contentType(ContentType.JSON)
                .body(Map.of(
                        "znamka", "Volkswagen",
                        "model", "Golf",
                        "letnik", 2020
                ))
                .when()
                .post("/uporabnik/" + uporabnikId + "/avto")
                .then()
                .statusCode(201)
                .extract()
                .path("id");

        given()
                .contentType(ContentType.JSON)
                .body(Map.of(
                        "znamka", "BMW",
                        "model", "320d",
                        "letnik", 2100
                ))
                .when()
                .put("/uporabnik/" + uporabnikId + "/avto/" + avtoId)
                .then()
                .statusCode(400);
    }

    // BRISANJE AVTOMOBILA
    @Test
    void uspesnoBrisanjeAvtomobilaVrne204() {
        String email = "brisanje" + UUID.randomUUID() + "@test.si";

        String uporabnikId = given()
                .contentType(ContentType.JSON)
                .body(Map.of(
                        "ime", "Test Uporabnik",
                        "email", email,
                        "geslo", "TestGeslo123"
                ))
                .when()
                .post("/uporabnik")
                .then()
                .statusCode(201)
                .extract()
                .path("id");

        String avtoId = given()
                .contentType(ContentType.JSON)
                .body(Map.of(
                        "znamka", "Volkswagen",
                        "model", "Golf",
                        "letnik", 2020
                ))
                .when()
                .post("/uporabnik/" + uporabnikId + "/avto")
                .then()
                .statusCode(201)
                .extract()
                .path("id");

        given()
                .when()
                .delete("/uporabnik/" + uporabnikId + "/avto/" + avtoId)
                .then()
                .statusCode(204);

        given()
                .when()
                .get("/uporabnik/" + uporabnikId + "/avto")
                .then()
                .statusCode(200)
                .body("$", hasSize(0));
    }

    @Test
    void brisanjeNeobstojecegaAvtomobilaVrne404() {
        String email = "neobstojecavto" + UUID.randomUUID() + "@test.si";

        String uporabnikId = given()
                .contentType(ContentType.JSON)
                .body(Map.of(
                        "ime", "Test Uporabnik",
                        "email", email,
                        "geslo", "TestGeslo123"
                ))
                .when()
                .post("/uporabnik")
                .then()
                .statusCode(201)
                .extract()
                .path("id");

        given()
                .when()
                .delete("/uporabnik/" + uporabnikId + "/avto/" + UUID.randomUUID())
                .then()
                .statusCode(404);
    }

    @Test
    void brisanjeAvtomobilaDrugegaUporabnikaVrne404() {
        String email1 = "lastnik1" + UUID.randomUUID() + "@test.si";
        String email2 = "lastnik2" + UUID.randomUUID() + "@test.si";

        String uporabnik1 = given()
                .contentType(ContentType.JSON)
                .body(Map.of(
                        "ime", "Prvi Uporabnik",
                        "email", email1,
                        "geslo", "TestGeslo123"
                ))
                .when()
                .post("/uporabnik")
                .then()
                .statusCode(201)
                .extract()
                .path("id");

        String uporabnik2 = given()
                .contentType(ContentType.JSON)
                .body(Map.of(
                        "ime", "Drugi Uporabnik",
                        "email", email2,
                        "geslo", "TestGeslo123"
                ))
                .when()
                .post("/uporabnik")
                .then()
                .statusCode(201)
                .extract()
                .path("id");

        String avtoId = given()
                .contentType(ContentType.JSON)
                .body(Map.of(
                        "znamka", "Volkswagen",
                        "model", "Golf",
                        "letnik", 2020
                ))
                .when()
                .post("/uporabnik/" + uporabnik1 + "/avto")
                .then()
                .statusCode(201)
                .extract()
                .path("id");

        given()
                .when()
                .delete("/uporabnik/" + uporabnik2 + "/avto/" + avtoId)
                .then()
                .statusCode(404);

        // Preverimo, da avtomobil še vedno pripada prvemu uporabniku.
        given()
                .when()
                .get("/uporabnik/" + uporabnik1 + "/avto")
                .then()
                .statusCode(200)
                .body("id", hasItem(avtoId));
    }
}
