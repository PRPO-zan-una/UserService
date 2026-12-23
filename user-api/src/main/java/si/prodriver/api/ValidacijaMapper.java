package si.prodriver.api;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.ValidationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class ValidacijaMapper
        implements ExceptionMapper<ValidationException> {

    @Override
    public Response toResponse(ValidationException izjema) {

        String sporocilo;

        if (izjema instanceof ConstraintViolationException) {

            ConstraintViolationException napaka =
                    (ConstraintViolationException) izjema;

            sporocilo = napaka.getConstraintViolations()
                    .stream()
                    .map(this::prevediKrsenje)
                    .reduce((a, b) -> a + "; " + b)
                    .orElse("Vhodni podatki niso veljavni.");

        } else {
            sporocilo = "Vhodni podatki niso veljavni.";
        }

        NapakaOdgovor napaka = new NapakaOdgovor(
                400,
                "Napačna zahteva",
                sporocilo
        );

        return Response.status(Response.Status.BAD_REQUEST)
                .entity(napaka)
                .build();
    }

    private String prevediKrsenje(ConstraintViolation<?> krsitev) {

        String polje = krsitev.getPropertyPath().toString();
        String sporocilo = krsitev.getMessage();

        if (sporocilo.contains("must match")) {
            return polje + ": vsebuje nedovoljene znake ali napačen zapis.";
        }

        if (sporocilo.contains("must not be null")) {
            return polje + ": je obvezen podatek.";
        }

        if (sporocilo.contains("must not be blank")) {
            return polje + ": ne sme biti prazno.";
        }

        if (sporocilo.contains("size must be between")) {
            return polje + ": dolžina podatka ni ustrezna.";
        }

        if (sporocilo.contains("must be greater than or equal to")) {
            return polje + ": vrednost je prenizka.";
        }

        if (sporocilo.contains("must be less than or equal to")) {
            return polje + ": vrednost je previsoka.";
        }

        if (sporocilo.contains("must be a well-formed email address")) {
            return polje + ": e-poštni naslov ni veljaven.";
        }

        return polje + ": podatek ni veljaven.";
    }
}
