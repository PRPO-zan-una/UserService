
package si.prodriver.persistence.entity;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;   
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;

@Entity
@Table(name = "uporabnik")
public class Uporabnik extends PanacheEntityBase {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    public UUID id;

    @Column(nullable = false)
    public String ime;

    @Column(nullable = false, unique = true)
    public String email;

    @Column(name = "geslo_hash", nullable = false)
    public String gesloHash;

    @Column(name = "created_at", nullable = false)
    public LocalDateTime createdAt;

    @OneToMany(
        mappedBy = "uporabnik",
        cascade = CascadeType.ALL,
        orphanRemoval = true,
        fetch = FetchType.LAZY
    )
    public List<Avto> avtomobili = new ArrayList<>();

    @PrePersist
    void predShranjevanjem() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    public void dodajAvto(Avto avto) {
        avtomobili.add(avto);
        avto.uporabnik = this;
    }

    public void odstraniAvto(Avto avto) {
        avtomobili.remove(avto);
        avto.uporabnik = null;
    }
}
