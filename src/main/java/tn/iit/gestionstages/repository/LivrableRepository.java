package tn.iit.gestionstages.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.iit.gestionstages.entity.Livrable;

public interface LivrableRepository extends JpaRepository<Livrable, Long> {
}
