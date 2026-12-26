package tn.iit.gestionstages.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.iit.gestionstages.entity.Reunion;

public interface ReunionRepository extends JpaRepository<Reunion, Long> {
}
