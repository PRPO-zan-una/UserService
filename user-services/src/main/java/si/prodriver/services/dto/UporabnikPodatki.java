package si.prodriver.services.dto;

import java.util.List;
import java.util.UUID;

public record UporabnikPodatki(
    UUID id,
    String ime,
    String email,
    List<AvtoPodatki> avtomobili
) {
}