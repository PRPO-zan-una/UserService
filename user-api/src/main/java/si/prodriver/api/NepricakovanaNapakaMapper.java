
package si.prodriver.api;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import org.jboss.logging.Logger;

@Provider
public class NepricakovanaNapakaMapper
        implements ExceptionMapper<Exception> {

    private static final Logger LOG =
            Logger.getLogger(NepricakovanaNapakaMapper.class);

    @Override
    public Response toResponse(Exception izjema) {

        // Ohranimo obstoječe HTTP statuse REST izjem.
        if (izjema instanceof WebApplicationException webIzjema) {
            return webIzjema.getResponse();
        }

        // Podrobnosti napake zabeležimo v strežniški dnevnik.
        LOG.error("Prišlo je do nepričakovane napake.", izjema);

        NapakaOdgovor napaka = new NapakaOdgovor(
                500,
                "Notranja napaka strežnika",
                "Prišlo je do nepričakovane napake na strežniku."
        );

        return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity(napaka)
                .build();
    }
}
