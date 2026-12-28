package si.prodriver.api;

import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Path;

import si.prodriver.api.model.Avto;
import si.prodriver.api.model.Uporabnik;
import si.prodriver.api.model.UporabnikInput;

import si.prodriver.services.UporabnikService;

import si.prodriver.services.dto.AvtoPodatki;
import si.prodriver.services.dto.UporabnikPodatki;

/**
 * REST adapter for user-related API operations.
 *
 * The API contract is generated from META-INF/openapi.yaml.
 * Business logic is delegated to user-services.
 */
@Path("/")
@ApplicationScoped
public class UporabnikVir implements UporabnikApi {

    private final UporabnikService uporabnikService;

    @Inject
    public UporabnikVir(UporabnikService uporabnikService) {
        this.uporabnikService = uporabnikService;
    }

    // Registracija uporabnika
    @Override
    public Uporabnik createUporabnik(
            @Valid @NotNull UporabnikInput uporabnikInput) {

        UporabnikPodatki podatki = uporabnikService.registrirajUporabnika(
                uporabnikInput.getIme(),
                uporabnikInput.getEmail(),
                uporabnikInput.getGeslo()
        );

        return pretvoriUporabnika(podatki);
    }

    // Pridobivanje uporabnika po ID-ju
    @Override
    public Uporabnik getUporabnikById(UUID uporabnikId) {

        UporabnikPodatki podatki =
                uporabnikService.pridobiUporabnika(uporabnikId);

        return pretvoriUporabnika(podatki);
    }

    // Pretvorba servisnega DTO v API model uporabnika
    private Uporabnik pretvoriUporabnika(UporabnikPodatki podatki) {

        Uporabnik uporabnik = new Uporabnik();

        uporabnik.setId(podatki.id());
        uporabnik.setIme(podatki.ime());
        uporabnik.setEmail(podatki.email());

        List<Avto> avtomobili = podatki.avtomobili()
                .stream()
                .map(this::pretvoriAvto)
                .toList();

        uporabnik.setAvtomobili(avtomobili);

        return uporabnik;
    }

    // Pretvorba servisnega DTO v API model avtomobila
    private Avto pretvoriAvto(AvtoPodatki podatki) {

        Avto avto = new Avto();

        avto.setId(podatki.id());
        avto.setZnamka(podatki.znamka());
        avto.setModel(podatki.model());
        avto.setLetnik(podatki.letnik());
        avto.setRegistrska(podatki.registrska());
        avto.setNaprava(podatki.naprava());

        return avto;
    }

    @Override
    public List<Uporabnik> getVsiUporabniki() {
        return uporabnikService.pridobiVseUporabnike()
                .stream()
                .map(this::pretvoriUporabnika)
                .toList();
    }
}
