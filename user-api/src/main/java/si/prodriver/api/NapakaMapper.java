package si.prodriver.api;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class NapakaMapper implements ExceptionMapper<IllegalArgumentException> {

    @Override
    public Response toResponse(IllegalArgumentException izjema) {

        NapakaOdgovor napaka = new NapakaOdgovor(
                400,
                "Napačna zahteva",
                izjema.getMessage()
        );

        return Response.status(Response.Status.BAD_REQUEST)
                .entity(napaka)
                .build();
    }
}
