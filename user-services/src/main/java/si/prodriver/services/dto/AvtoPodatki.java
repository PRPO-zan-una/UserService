package si.prodriver.services.dto;

import java.util.UUID;

public record AvtoPodatki(
    UUID id,
    String znamka,
    String model,
    Integer letnik,
    String registrska,
    String naprava
) {
}