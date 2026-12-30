package si.prodriver.services;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class GesloServiceTest {

    private final GesloService gesloService = new GesloService();

    @Test
    void hashirajGesloVrneHashVPravilnemFormatu() {
        String hash = gesloService.hashirajGeslo("mojeGeslo123");

        String[] deli = hash.split("\\$");
        assertEquals(4, deli.length);
        assertEquals("pbkdf2", deli[0]);
        assertEquals("310000", deli[1]);
        assertFalse(deli[2].isBlank());
        assertFalse(deli[3].isBlank());
    }

    @Test
    void enakoGesloUstvariRazlicnaHashaZaradiNakljucneSoli() {
        String prviHash = gesloService.hashirajGeslo("mojeGeslo123");
        String drugiHash = gesloService.hashirajGeslo("mojeGeslo123");

        assertNotEquals(prviHash, drugiHash);
        assertTrue(gesloService.preveriGeslo("mojeGeslo123", prviHash));
        assertTrue(gesloService.preveriGeslo("mojeGeslo123", drugiHash));
    }

    @Test
    void preveriGesloVrneTrueZaPravilnoGeslo() {
        String hash = gesloService.hashirajGeslo("pravilnoGeslo");

        assertTrue(gesloService.preveriGeslo("pravilnoGeslo", hash));
    }

    @Test
    void preveriGesloVrneFalseZaNapacnoGeslo() {
        String hash = gesloService.hashirajGeslo("pravilnoGeslo");

        assertFalse(gesloService.preveriGeslo("napacnoGeslo", hash));
    }

    @Test
    void hashirajGesloZavrneNull() {
        assertThrows(IllegalArgumentException.class,
                () -> gesloService.hashirajGeslo(null));
    }

    @Test
    void preveriGesloVrneFalseZaNullVrednosti() {
        assertAll(
                () -> assertFalse(gesloService.preveriGeslo(null, "hash")),
                () -> assertFalse(gesloService.preveriGeslo("geslo", null))
        );
    }

    @Test
    void preveriGesloVrneFalseZaNeveljavenFormat() {
        assertAll(
                () -> assertFalse(gesloService.preveriGeslo("geslo", "")),
                () -> assertFalse(gesloService.preveriGeslo("geslo", "nek-algoritem$100$abc$def")),
                () -> assertFalse(gesloService.preveriGeslo("geslo", "pbkdf2$100"))
        );
    }

    @Test
    void preveriGesloVrneFalseZaNeveljavnoSteviloPonovitev() {
        assertAll(
                () -> assertFalse(gesloService.preveriGeslo("geslo", "pbkdf2$0$YWJj$YWJj")),
                () -> assertFalse(gesloService.preveriGeslo("geslo", "pbkdf2$1000001$YWJj$YWJj")),
                () -> assertFalse(gesloService.preveriGeslo("geslo", "pbkdf2$abc$YWJj$YWJj"))
        );
    }

    @Test
    void preveriGesloVrneFalseZaNeveljavnoSolAliHash() {
        assertFalse(gesloService.preveriGeslo("geslo", "pbkdf2$100$YWJj$YWJj"));
    }
}
