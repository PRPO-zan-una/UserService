package si.prodriver.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.time.Year;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import si.prodriver.persistence.entity.Avto;
import si.prodriver.persistence.entity.Uporabnik;
import si.prodriver.persistence.repository.AvtoRepository;
import si.prodriver.persistence.repository.UporabnikRepository;
import si.prodriver.services.dto.AvtoPodatki;
import si.prodriver.services.exception.VirNeObstajaException;

@ExtendWith(MockitoExtension.class)
class AvtoServiceTest {

    @Mock
    AvtoRepository avtoRepository;

    @Mock
    UporabnikRepository uporabnikRepository;

    @InjectMocks
    AvtoService avtoService;

    private UUID uporabnikId;
    private UUID avtoId;

    @BeforeEach
    void nastaviPodatke() {
        uporabnikId = UUID.randomUUID();
        avtoId = UUID.randomUUID();
    }

    @Test
    void pridobiAvtomobileVrneAvtomobileUporabnika() {
        Uporabnik uporabnik = ustvariUporabnika();
        Avto avto = ustvariAvto(uporabnik);
        when(uporabnikRepository.findById(uporabnikId)).thenReturn(uporabnik);
        when(avtoRepository.najdiPoUporabniku(uporabnikId)).thenReturn(List.of(avto));

        List<AvtoPodatki> rezultat = avtoService.pridobiAvtomobile(uporabnikId);

        assertEquals(1, rezultat.size());
        assertEquals(avtoId, rezultat.get(0).id());
        assertEquals("Toyota", rezultat.get(0).znamka());
        assertEquals("Corolla", rezultat.get(0).model());
    }

    @Test
    void pridobiAvtomobileZavrneNeobstojecegaUporabnika() {
        when(uporabnikRepository.findById(uporabnikId)).thenReturn(null);

        assertThrows(VirNeObstajaException.class,
                () -> avtoService.pridobiAvtomobile(uporabnikId));

        verifyNoInteractions(avtoRepository);
    }

    @Test
    void dodajAvtoPovezeAvtoZUporabnikomInShrani() {
        Uporabnik uporabnik = ustvariUporabnika();
        when(uporabnikRepository.findById(uporabnikId)).thenReturn(uporabnik);

        AvtoPodatki rezultat = avtoService.dodajAvto(
                uporabnikId, "Toyota", "Corolla", 2022, "LJ-ABC-123", "OBD-1");

        assertEquals("Toyota", rezultat.znamka());
        assertEquals("Corolla", rezultat.model());
        assertEquals(2022, rezultat.letnik());
        assertEquals(1, uporabnik.avtomobili.size());
        assertSame(uporabnik, uporabnik.avtomobili.get(0).uporabnik);

        verify(avtoRepository).persist(any(Avto.class));
    }

    @Test
    void dodajAvtoZavrneLetnikVPrihodnosti() {
        assertThrows(IllegalArgumentException.class,
                () -> avtoService.dodajAvto(
                        uporabnikId, "Toyota", "Corolla",
                        Year.now().getValue() + 1, "LJ-ABC-123", null));

        verifyNoInteractions(uporabnikRepository, avtoRepository);
    }

    @Test
    void dodajAvtoZavrneNeobstojecegaUporabnika() {
        when(uporabnikRepository.findById(uporabnikId)).thenReturn(null);

        assertThrows(VirNeObstajaException.class,
                () -> avtoService.dodajAvto(
                        uporabnikId, "Toyota", "Corolla", 2022, "LJ-ABC-123", null));

        verifyNoInteractions(avtoRepository);
    }

    @Test
    void posodobiAvtoSpremeniPodatkeObstojecegaAvtomobila() {
        Avto avto = ustvariAvto(ustvariUporabnika());
        when(avtoRepository.najdiPoIdInUporabniku(avtoId, uporabnikId)).thenReturn(avto);

        AvtoPodatki rezultat = avtoService.posodobiAvto(
                uporabnikId, avtoId, "Skoda", "Octavia", 2023, "MB-XYZ-456", "OBD-2");

        assertEquals("Skoda", rezultat.znamka());
        assertEquals("Octavia", rezultat.model());
        assertEquals(2023, rezultat.letnik());
        assertEquals("MB-XYZ-456", rezultat.registrska());
        assertEquals("OBD-2", rezultat.naprava());
    }

    @Test
    void posodobiAvtoZavrneLetnikVPrihodnosti() {
        assertThrows(IllegalArgumentException.class,
                () -> avtoService.posodobiAvto(
                        uporabnikId, avtoId, "Skoda", "Octavia",
                        Year.now().getValue() + 1, "MB-XYZ-456", null));

        verifyNoInteractions(avtoRepository);
    }

    @Test
    void posodobiAvtoZavrneAvtoKiNeObstajaAliNePripadaUporabniku() {
        when(avtoRepository.najdiPoIdInUporabniku(avtoId, uporabnikId)).thenReturn(null);

        assertThrows(VirNeObstajaException.class,
                () -> avtoService.posodobiAvto(
                        uporabnikId, avtoId, "Skoda", "Octavia", 2023, "MB-XYZ-456", null));
    }

    @Test
    void odstraniAvtoOdstraniPovezavoZUporabnikom() {
        Uporabnik uporabnik = ustvariUporabnika();
        Avto avto = ustvariAvto(uporabnik);
        uporabnik.dodajAvto(avto);
        when(avtoRepository.najdiPoIdInUporabniku(avtoId, uporabnikId)).thenReturn(avto);

        avtoService.odstraniAvto(uporabnikId, avtoId);

        assertTrue(uporabnik.avtomobili.isEmpty());
        assertNull(avto.uporabnik);
    }

    @Test
    void odstraniAvtoZavrneAvtoKiNeObstajaAliNePripadaUporabniku() {
        when(avtoRepository.najdiPoIdInUporabniku(avtoId, uporabnikId)).thenReturn(null);

        assertThrows(VirNeObstajaException.class,
                () -> avtoService.odstraniAvto(uporabnikId, avtoId));
    }

    @Test
    void dodajAvtoDovoliNeznanLetnik() {
        Uporabnik uporabnik = ustvariUporabnika();
        when(uporabnikRepository.findById(uporabnikId)).thenReturn(uporabnik);

        AvtoPodatki rezultat = avtoService.dodajAvto(
                uporabnikId, "Toyota", "Corolla", null, null, null);

        assertNull(rezultat.letnik());
        verify(avtoRepository).persist(any(Avto.class));
    }

    private Uporabnik ustvariUporabnika() {
        Uporabnik uporabnik = new Uporabnik();
        uporabnik.id = uporabnikId;
        uporabnik.ime = "Ana";
        uporabnik.email = "ana@example.com";
        return uporabnik;
    }

    private Avto ustvariAvto(Uporabnik uporabnik) {
        Avto avto = new Avto();
        avto.id = avtoId;
        avto.znamka = "Toyota";
        avto.model = "Corolla";
        avto.letnik = 2022;
        avto.registrska = "LJ-ABC-123";
        avto.naprava = "OBD-1";
        avto.uporabnik = uporabnik;
        return avto;
    }
}
