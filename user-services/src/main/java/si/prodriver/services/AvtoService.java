package si.prodriver.services;

import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import si.prodriver.persistence.entity.Avto;
import si.prodriver.persistence.entity.Uporabnik;
import si.prodriver.persistence.repository.AvtoRepository;
import si.prodriver.persistence.repository.UporabnikRepository;
import si.prodriver.services.dto.AvtoPodatki;

import si.prodriver.services.exception.VirNeObstajaException;

import java.time.Year;

@ApplicationScoped
public class AvtoService {

    @Inject
    AvtoRepository avtoRepository;

    @Inject
    UporabnikRepository uporabnikRepository;

    // Pridobivanje vseh avtomobilov uporabnika
    @Transactional
    public List<AvtoPodatki> pridobiAvtomobile(UUID uporabnikId) {
        Uporabnik uporabnik = uporabnikRepository.findById(uporabnikId);

        if (uporabnik == null) {
            throw new VirNeObstajaException("Uporabnik ne obstaja.");
        }

        return avtoRepository.najdiPoUporabniku(uporabnikId)
                .stream()
                .map(this::pretvoriAvto)
                .toList();
    }

    // Dodajanje novega avtomobila uporabniku
    @Transactional
    public AvtoPodatki dodajAvto(UUID uporabnikId, String znamka, String model, Integer letnik, String registrska, String naprava) {
        preveriLetnik(letnik);

        Uporabnik uporabnik = uporabnikRepository.findById(uporabnikId);

        if (uporabnik == null) {
            throw new VirNeObstajaException("Uporabnik ne obstaja.");
        }

        Avto avto = new Avto();

        avto.znamka = znamka;
        avto.model = model;
        avto.letnik = letnik;
        avto.registrska = registrska;
        avto.naprava = naprava;

        uporabnik.dodajAvto(avto);

        avtoRepository.persist(avto);

        return pretvoriAvto(avto);
    }

    // Posodabljanje avtomobila
    @Transactional
    public AvtoPodatki posodobiAvto(UUID uporabnikId, UUID avtoId, String znamka, String model, Integer letnik, String registrska, String naprava) {
        preveriLetnik(letnik);

        Avto avto = avtoRepository.najdiPoIdInUporabniku(
                avtoId, uporabnikId);

        if (avto == null) {
            throw new VirNeObstajaException("Avtomobil ne obstaja ali ne pripada temu uporabniku.");
        }

        avto.znamka = znamka;
        avto.model = model;
        avto.letnik = letnik;
        avto.registrska = registrska;
        avto.naprava = naprava;

        return pretvoriAvto(avto);
    }

    // Brisanje avtomobila
    @Transactional
    public void odstraniAvto(UUID uporabnikId, UUID avtoId) {
        Avto avto = avtoRepository.najdiPoIdInUporabniku(
                avtoId, uporabnikId);

        if (avto == null) {
            throw new VirNeObstajaException("Avtomobil ne obstaja ali ne pripada temu uporabniku.");
        }

        avto.uporabnik.odstraniAvto(avto);
    }

    // Pretvorba entitete v DTO
    private AvtoPodatki pretvoriAvto(Avto entiteta) {
        return new AvtoPodatki(entiteta.id, entiteta.znamka, entiteta.model, entiteta.letnik, entiteta.registrska, entiteta.naprava);
    }

    private void preveriLetnik(Integer letnik) {
    if (letnik != null && letnik > Year.now().getValue()) {
        throw new IllegalArgumentException(
                "Letnik avtomobila ne sme biti v prihodnosti."
        );
    }
}
}
