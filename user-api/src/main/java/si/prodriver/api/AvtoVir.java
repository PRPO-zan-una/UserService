package si.prodriver.api;

import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Path;

import si.prodriver.api.model.Avto;
import si.prodriver.api.model.AvtoInput;

import si.prodriver.services.AvtoService;
import si.prodriver.services.dto.AvtoPodatki;

/**
 * REST adapter for car-related API operations.
 *
 * The API contract is generated from META-INF/openapi.yaml.
 * Business logic is delegated to user-services.
 */
@Path("/uporabnik/{uporabnikId}/avto")
@ApplicationScoped
public class AvtoVir implements AvtoApi {

    @Inject
    AvtoService avtoService;

    // Dodajanje avtomobila uporabniku
    @Override
    public Avto createUporabnikAvto(
            UUID uporabnikId,
            @Valid @NotNull AvtoInput avtoInput) {

        AvtoPodatki podatki = avtoService.dodajAvto(
                uporabnikId,
                avtoInput.getZnamka(),
                avtoInput.getModel(),
                avtoInput.getLetnik(),
                avtoInput.getRegistrska(),
                avtoInput.getNaprava()
        );

        return pretvoriAvto(podatki);
    }

    // Brisanje avtomobila
    @Override
    public void deleteUporabnikAvto(UUID uporabnikId, UUID avtoId) {

        avtoService.odstraniAvto(uporabnikId, avtoId);
    }

    // Pridobivanje vseh avtomobilov uporabnika
    @Override
    public List<Avto> getUporabnikAvtomobili(UUID uporabnikId) {

        return avtoService.pridobiAvtomobile(uporabnikId)
                .stream()
                .map(this::pretvoriAvto)
                .toList();
    }

    // Posodabljanje avtomobila
    @Override
    public Avto updateUporabnikAvto(
            UUID uporabnikId,
            UUID avtoId,
            @Valid @NotNull AvtoInput avtoInput) {

        AvtoPodatki podatki = avtoService.posodobiAvto(
                uporabnikId,
                avtoId,
                avtoInput.getZnamka(),
                avtoInput.getModel(),
                avtoInput.getLetnik(),
                avtoInput.getRegistrska(),
                avtoInput.getNaprava()
        );

        return pretvoriAvto(podatki);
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
}
