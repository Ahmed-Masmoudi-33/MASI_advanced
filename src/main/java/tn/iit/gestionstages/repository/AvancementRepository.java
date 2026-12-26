package tn.iit.gestionstages.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.iit.gestionstages.entity.Avancement;

public interface AvancementRepository extends JpaRepository<Avancement, Long> {
}
