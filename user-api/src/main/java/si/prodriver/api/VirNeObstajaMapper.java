
package si.prodriver.api;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import si.prodriver.services.exception.VirNeObstajaException;

@Provider
public class VirNeObstajaMapper
        implements ExceptionMapper<VirNeObstajaException> {

    @Override
    public Response toResponse(VirNeObstajaException izjema) {

        NapakaOdgovor napaka = new NapakaOdgovor(
                404,
                "Vir ni najden",
                izjema.getMessage()
        );

        return Response.status(Response.Status.NOT_FOUND)
                .entity(napaka)
                .build();
    }
}
