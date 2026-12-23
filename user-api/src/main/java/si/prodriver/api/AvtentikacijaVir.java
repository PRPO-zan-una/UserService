package si.prodriver.api;

import si.prodriver.api.model.PrijavaInput;
import si.prodriver.api.model.PrijavaOdgovor;
import si.prodriver.api.model.Uporabnik;
import si.prodriver.services.AvtentikacijaService;
import si.prodriver.services.dto.UporabnikPodatki;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

@ApplicationScoped
public class AvtentikacijaVir implements AvtentikacijaApi {

    @Inject
    AvtentikacijaService avtentikacijaService;

    @Override
    public PrijavaOdgovor prijavaUporabnika(
            @Valid @NotNull PrijavaInput prijavaInput) {

        UporabnikPodatki podatki =
                avtentikacijaService.prijaviUporabnika(
                        prijavaInput.getEmail(),
                        prijavaInput.getGeslo()
                );

        Uporabnik uporabnik = new Uporabnik();
        uporabnik.setId(podatki.id());
        uporabnik.setIme(podatki.ime());
        uporabnik.setEmail(podatki.email());

        PrijavaOdgovor odgovor = new PrijavaOdgovor();
        odgovor.setUporabnik(uporabnik);

        return odgovor;
    }
}
