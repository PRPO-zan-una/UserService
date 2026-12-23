package si.prodriver.api;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import si.prodriver.services.exception.NapacnaPrijavaException;

@Provider
public class NapacnaPrijavaMapper
        implements ExceptionMapper<NapacnaPrijavaException> {

    @Override
    public Response toResponse(NapacnaPrijavaException izjema) {

        NapakaOdgovor napaka = new NapakaOdgovor(
                401,
                "Napačna prijava",
                izjema.getMessage()
        );

        return Response.status(Response.Status.UNAUTHORIZED)
                .entity(napaka)
                .build();
    }
}
