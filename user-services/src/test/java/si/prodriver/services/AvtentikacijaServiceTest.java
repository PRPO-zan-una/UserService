package si.prodriver.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import si.prodriver.persistence.entity.Avto;
import si.prodriver.persistence.entity.Uporabnik;
import si.prodriver.persistence.repository.UporabnikRepository;
import si.prodriver.services.dto.UporabnikPodatki;
import si.prodriver.services.exception.NapacnaPrijavaException;

@ExtendWith(MockitoExtension.class)
class AvtentikacijaServiceTest {

    @Mock
    UporabnikRepository uporabnikRepository;

    @Mock
    GesloService gesloService;

    @InjectMocks
    AvtentikacijaService avtentikacijaService;

    @Test
    void prijaviUporabnikaNormaliziraEmailInVrnePodatke() {
        UUID uporabnikId = UUID.randomUUID();
        Uporabnik uporabnik = new Uporabnik();
        uporabnik.id = uporabnikId;
        uporabnik.ime = "Ana";
        uporabnik.email = "ana@example.com";
        uporabnik.gesloHash = "hash";
        uporabnik.avtomobili.add(ustvariAvto(uporabnik));

        when(uporabnikRepository.najdiPoEmailu("ana@example.com")).thenReturn(uporabnik);
        when(gesloService.preveriGeslo("skrivnost", "hash")).thenReturn(true);

        UporabnikPodatki rezultat = avtentikacijaService.prijaviUporabnika(
                "  ANA@Example.COM ", "skrivnost");

        assertEquals(uporabnikId, rezultat.id());
        assertEquals("Ana", rezultat.ime());
        assertEquals("ana@example.com", rezultat.email());
        assertEquals(1, rezultat.avtomobili().size());
        assertEquals("Toyota", rezultat.avtomobili().get(0).znamka());

        verify(uporabnikRepository).najdiPoEmailu("ana@example.com");
        verify(gesloService).preveriGeslo("skrivnost", "hash");
    }

    @Test
    void prijavaZavrnePrazenEmail() {
        assertAll(
                () -> assertThrows(NapacnaPrijavaException.class,
                        () -> avtentikacijaService.prijaviUporabnika(null, "geslo")),
                () -> assertThrows(NapacnaPrijavaException.class,
                        () -> avtentikacijaService.prijaviUporabnika("  ", "geslo"))
        );

        verifyNoInteractions(uporabnikRepository, gesloService);
    }

    @Test
    void prijavaZavrneNeobstojecegaUporabnika() {
        when(uporabnikRepository.najdiPoEmailu("ana@example.com")).thenReturn(null);

        assertThrows(NapacnaPrijavaException.class,
                () -> avtentikacijaService.prijaviUporabnika("ana@example.com", "geslo"));

        verifyNoInteractions(gesloService);
    }

    @Test
    void prijavaZavrneNapacnoGeslo() {
        Uporabnik uporabnik = new Uporabnik();
        uporabnik.gesloHash = "hash";
        uporabnik.avtomobili = List.of();

        when(uporabnikRepository.najdiPoEmailu("ana@example.com")).thenReturn(uporabnik);
        when(gesloService.preveriGeslo("napacno", "hash")).thenReturn(false);

        assertThrows(NapacnaPrijavaException.class,
                () -> avtentikacijaService.prijaviUporabnika("ana@example.com", "napacno"));

        verify(gesloService).preveriGeslo("napacno", "hash");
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
