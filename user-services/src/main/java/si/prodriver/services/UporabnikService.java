package si.prodriver.services;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import si.prodriver.persistence.entity.Avto;
import si.prodriver.persistence.entity.Uporabnik;
import si.prodriver.persistence.repository.UporabnikRepository;
import si.prodriver.services.dto.AvtoPodatki;
import si.prodriver.services.dto.UporabnikPodatki;
import si.prodriver.services.exception.UporabnikZeObstajaException;
import si.prodriver.services.exception.VirNeObstajaException;

@ApplicationScoped
public class UporabnikService {

    private final UporabnikRepository uporabnikRepository;
    private final GesloService gesloService;

    @Inject
    public UporabnikService(
            UporabnikRepository uporabnikRepository,
            GesloService gesloService) {
        this.uporabnikRepository = uporabnikRepository;
        this.gesloService = gesloService;
    }

    @Transactional
    public UporabnikPodatki registrirajUporabnika(
            String ime,
            String email,
            String geslo) {

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("E-poštni naslov ne sme biti prazen.");
        }

        // Poenotimo zapis emaila pred preverjanjem in shranjevanjem.
        email = email.trim().toLowerCase(Locale.ROOT);

        if (uporabnikRepository.obstajaEmail(email)) {
            throw new UporabnikZeObstajaException(
                "Uporabnik s tem e-poštnim naslovom že obstaja."
            );
        }

        Uporabnik novUporabnik = new Uporabnik();

        novUporabnik.ime = ime;
        novUporabnik.email = email;
        novUporabnik.gesloHash = gesloService.hashirajGeslo(geslo);

        uporabnikRepository.persist(novUporabnik);

        return pretvoriUporabnika(novUporabnik);
    }

    @Transactional
    public UporabnikPodatki pridobiUporabnika(UUID uporabnikId) {

        Uporabnik uporabnik = uporabnikRepository.findById(uporabnikId);

        if (uporabnik == null) {
            throw new VirNeObstajaException("Uporabnik ne obstaja.");
        }

        return pretvoriUporabnika(uporabnik);
    }

    private UporabnikPodatki pretvoriUporabnika(Uporabnik entiteta) {

        List<AvtoPodatki> avtomobili = entiteta.avtomobili.stream()
            .map(this::pretvoriAvto)
            .toList();

        return new UporabnikPodatki(
            entiteta.id,
            entiteta.ime,
            entiteta.email,
            avtomobili
        );
    }

    private AvtoPodatki pretvoriAvto(Avto entiteta) {

        return new AvtoPodatki(
            entiteta.id,
            entiteta.znamka,
            entiteta.model,
            entiteta.letnik,
            entiteta.registrska,
            entiteta.naprava
        );
    }

    @Transactional
    public List<UporabnikPodatki> pridobiVseUporabnike() {

        return uporabnikRepository.listAll()
            .stream()
            .map(this::pretvoriUporabnika)
            .toList();
    }
}
