package si.prodriver.services;

import java.util.List;
import java.util.Locale;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import si.prodriver.persistence.entity.Uporabnik;
import si.prodriver.persistence.repository.UporabnikRepository;
import si.prodriver.services.dto.AvtoPodatki;
import si.prodriver.services.dto.UporabnikPodatki;
import si.prodriver.services.exception.NapacnaPrijavaException;

@ApplicationScoped
public class AvtentikacijaService {

    @Inject
    UporabnikRepository uporabnikRepository;

    @Inject
    GesloService gesloService;

    // Preverjanje prijavnih podatkov uporabnika
    @Transactional
    public UporabnikPodatki prijaviUporabnika(
            String email,
            String geslo) {

        if (email == null || email.isBlank()) {
            throw new NapacnaPrijavaException(
                    "Napačen e-poštni naslov ali geslo."
            );
        }

        // Poenotimo zapis emaila pred iskanjem.
        email = email.trim().toLowerCase(Locale.ROOT);

        // Poiščemo uporabnika po email naslovu
        Uporabnik uporabnik = uporabnikRepository.najdiPoEmailu(email);

        // Preverimo, ali uporabnik obstaja
        if (uporabnik == null) {
            throw new NapacnaPrijavaException(
                    "Napačen e-poštni naslov ali geslo."
            );
        }

        // Preverimo vneseno geslo proti shranjenemu zgoščenemu geslu
        boolean gesloPravilno = gesloService.preveriGeslo(
                geslo,
                uporabnik.gesloHash
        );

        if (!gesloPravilno) {
            throw new NapacnaPrijavaException(
                    "Napačen e-poštni naslov ali geslo."
            );
        }

        // Pretvorimo uporabnika v DTO
        List<AvtoPodatki> avtomobili = uporabnik.avtomobili.stream()
                .map(avto -> new AvtoPodatki(
                        avto.id,
                        avto.znamka,
                        avto.model,
                        avto.letnik,
                        avto.registrska,
                        avto.naprava
                ))
                .toList();

        return new UporabnikPodatki(
                uporabnik.id,
                uporabnik.ime,
                uporabnik.email,
                avtomobili
        );
    }
}
