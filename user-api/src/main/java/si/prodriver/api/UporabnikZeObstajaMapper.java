package si.prodriver.api;

import si.prodriver.services.exception.UporabnikZeObstajaException;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class UporabnikZeObstajaMapper
        implements ExceptionMapper<UporabnikZeObstajaException> {

    @Override
    public Response toResponse(UporabnikZeObstajaException izjema) {
        NapakaOdgovor napaka = new NapakaOdgovor(
                409,
                "Podatek je že zaseden",
                izjema.getMessage()
        );

        return Response.status(Response.Status.CONFLICT)
                .entity(napaka)
                .build();
    }
}
