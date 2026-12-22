
package si.prodriver.persistence.repository;

import java.util.UUID;

import jakarta.enterprise.context.ApplicationScoped;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import si.prodriver.persistence.entity.Uporabnik;

@ApplicationScoped
public class UporabnikRepository implements PanacheRepositoryBase<Uporabnik, UUID> {

    public Uporabnik najdiPoEmailu(String email) {
        return find("email", email).firstResult();
    }

    public boolean obstajaEmail(String email) {
        return count("email", email) > 0;
    }
}
