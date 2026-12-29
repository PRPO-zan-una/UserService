package si.prodriver.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import si.prodriver.persistence.entity.Avto;
import si.prodriver.persistence.entity.Uporabnik;
import si.prodriver.persistence.repository.UporabnikRepository;
import si.prodriver.services.dto.UporabnikPodatki;
import si.prodriver.services.exception.UporabnikZeObstajaException;
import si.prodriver.services.exception.VirNeObstajaException;

@ExtendWith(MockitoExtension.class)
class UporabnikServiceTest {

    @Mock
    UporabnikRepository uporabnikRepository;

    @Mock
    GesloService gesloService;

    @InjectMocks
    UporabnikService uporabnikService;

    private UUID uporabnikId;

    @BeforeEach
    void nastaviPodatke() {
        uporabnikId = UUID.randomUUID();
    }

    @Test
    void registrirajUporabnikaNormaliziraEmailInShraniZgoščenoGeslo() {
        when(uporabnikRepository.obstajaEmail("test@example.com")).thenReturn(false);
        when(gesloService.hashirajGeslo("skrivnost")).thenReturn("hash-vrednost");

        // V produkciji ID dodeli baza prek @GeneratedValue.
        // Ker je repozitorij v unit testu mock, simuliramo dodelitev ID-ja.
        doAnswer(invocation -> {
            Uporabnik shranjenUporabnik = invocation.getArgument(0);
            shranjenUporabnik.id = uporabnikId;
            return null;
        }).when(uporabnikRepository).persist(any(Uporabnik.class));

        UporabnikPodatki rezultat = uporabnikService.registrirajUporabnika(
                "Ana", "  TEST@Example.COM  ", "skrivnost");

        assertEquals("Ana", rezultat.ime());
        assertEquals("test@example.com", rezultat.email());
        assertNotNull(rezultat.id());
        assertTrue(rezultat.avtomobili().isEmpty());

        verify(uporabnikRepository).obstajaEmail("test@example.com");
        verify(gesloService).hashirajGeslo("skrivnost");
        ArgumentCaptor<Uporabnik> captor = ArgumentCaptor.forClass(Uporabnik.class);
        verify(uporabnikRepository).persist(captor.capture());
        Uporabnik shranjen = captor.getValue();
        assertEquals("test@example.com", shranjen.email);
        assertEquals("hash-vrednost", shranjen.gesloHash);
        assertEquals("Ana", shranjen.ime);
    }

    @Test
    void registrirajUporabnikaZavrnePrazenEmail() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> uporabnikService.registrirajUporabnika("Ana", null, "geslo")),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> uporabnikService.registrirajUporabnika("Ana", "   ", "geslo"))
        );

        verifyNoInteractions(uporabnikRepository, gesloService);
    }

    @Test
    void registrirajUporabnikaZavrneObstojecEmail() {
        when(uporabnikRepository.obstajaEmail("ana@example.com")).thenReturn(true);

        assertThrows(UporabnikZeObstajaException.class,
                () -> uporabnikService.registrirajUporabnika(
                        "Ana", "ANA@example.com", "geslo"));

        verify(uporabnikRepository, never()).persist(any(Uporabnik.class));
        verifyNoInteractions(gesloService);
    }

    @Test
    void pridobiUporabnikaVrnePodatkeInAvtomobile() {
        Uporabnik uporabnik = ustvariUporabnika();
        Avto avto = ustvariAvto(uporabnik);
        uporabnik.avtomobili.add(avto);

        when(uporabnikRepository.findById(uporabnikId)).thenReturn(uporabnik);

        UporabnikPodatki rezultat = uporabnikService.pridobiUporabnika(uporabnikId);

        assertEquals(uporabnikId, rezultat.id());
        assertEquals("Ana", rezultat.ime());
        assertEquals("ana@example.com", rezultat.email());
        assertEquals(1, rezultat.avtomobili().size());
        assertEquals("Toyota", rezultat.avtomobili().get(0).znamka());
        assertEquals("Corolla", rezultat.avtomobili().get(0).model());
    }

    @Test
    void pridobiUporabnikaZavrneNeobstojecegaUporabnika() {
        when(uporabnikRepository.findById(uporabnikId)).thenReturn(null);

        assertThrows(VirNeObstajaException.class,
                () -> uporabnikService.pridobiUporabnika(uporabnikId));
    }

    @Test
    void pridobiVseUporabnikePretvoriVPodatke() {
        Uporabnik prvi = ustvariUporabnika();
        Uporabnik drugi = new Uporabnik();
        drugi.id = UUID.randomUUID();
        drugi.ime = "Boris";
        drugi.email = "boris@example.com";

        when(uporabnikRepository.listAll()).thenReturn(List.of(prvi, drugi));

        List<UporabnikPodatki> rezultat = uporabnikService.pridobiVseUporabnike();

        assertEquals(2, rezultat.size());
        assertEquals("Ana", rezultat.get(0).ime());
        assertEquals("Boris", rezultat.get(1).ime());
        assertTrue(rezultat.get(1).avtomobili().isEmpty());
    }

    private Uporabnik ustvariUporabnika() {
        Uporabnik uporabnik = new Uporabnik();
        uporabnik.id = uporabnikId;
        uporabnik.ime = "Ana";
        uporabnik.email = "ana@example.com";
        uporabnik.gesloHash = "hash";
        return uporabnik;
    }

    private Avto ustvariAvto(Uporabnik uporabnik) {
        Avto avto = new Avto();
        avto.id = UUID.randomUUID();
        avto.znamka = "Toyota";
        avto.model = "Corolla";
        avto.letnik = 2022;
        avto.registrska = "LJ-ABC-123";
        avto.naprava = "OBD-1";
        avto.uporabnik = uporabnik;
        return avto;
    }
}
