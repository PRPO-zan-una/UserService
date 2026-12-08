package si.prodriver.api;

import java.util.UUID;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import si.prodriver.api.model.Avto;
import si.prodriver.api.model.AvtoInput;
import si.prodriver.api.model.Uporabnik;
import si.prodriver.api.model.UporabnikInput;

/**
 * REST adapter for user-related API operations.
 *
 * The API contract is generated from META-INF/openapi.yaml.
 * Business logic should be delegated to user-services.
 */
@ApplicationScoped
public class UporabnikVir implements UporabnikApi {

    @Override
    public Avto updateUporabnikAvto(
            UUID uporabnikId,
            @Valid @NotNull AvtoInput avtoInput) {
        // TODO: Delegate to the user-services module.
        throw new UnsupportedOperationException("User car update is not implemented yet");
    }

    @Override
    public Uporabnik getUporabnikById(UUID uporabnikId) {
        // TODO: Delegate to the user-services module.
        throw new UnsupportedOperationException("Getting a user is not implemented yet");
    }

    @Override
    public Uporabnik createUporabnik(
            UUID uporabnikId,
            @Valid @NotNull UporabnikInput uporabnikInput) {
        // TODO: Delegate to the user-services module.
        throw new UnsupportedOperationException("Creating a user is not implemented yet");
    }
}
