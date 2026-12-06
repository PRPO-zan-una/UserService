package si.prodriver;

import si.prodriver.model.Avto;
import si.prodriver.model.AvtoInput;
import si.prodriver.model.Uporabnik;
import si.prodriver.model.UporabnikInput;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public class ApiResources implements UporabnikApi{

    @Override
    public Avto uporabnikUporabnikIdAvtoPut(UUID uporabnikId, @Valid @NotNull AvtoInput avtoInput) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'uporabnikUporabnikIdAvtoPut'");
    }

    @Override
    public Uporabnik uporabnikUporabnikIdGet(UUID uporabnikId) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'uporabnikUporabnikIdGet'");
    }

    @Override
    public Uporabnik uporabnikUporabnikIdPost(UUID uporabnikId, @Valid @NotNull UporabnikInput uporabnikInput) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'uporabnikUporabnikIdPost'");
    }
    
}
