
package si.prodriver.persistence.repository;

import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.ApplicationScoped;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import si.prodriver.persistence.entity.Avto;

@ApplicationScoped
public class AvtoRepository implements PanacheRepositoryBase<Avto, UUID> {

    public List<Avto> najdiPoUporabniku(UUID uporabnikId) {
        return find("uporabnik.id", uporabnikId).list();
    }

    public Avto najdiPoIdInUporabniku(UUID avtoId, UUID uporabnikId) {
        return find("id = ?1 and uporabnik.id = ?2", avtoId, uporabnikId)
                .firstResult();
    }
}
