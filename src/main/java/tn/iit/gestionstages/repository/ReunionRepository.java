package tn.iit.gestionstages.repository;

import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.iit.gestionstages.entity.Reunion;

public interface ReunionRepository extends JpaRepository<Reunion, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from Reunion r where r.id = :id")
    Optional<Reunion> trouverPourModification(@Param("id") Long id);
}
