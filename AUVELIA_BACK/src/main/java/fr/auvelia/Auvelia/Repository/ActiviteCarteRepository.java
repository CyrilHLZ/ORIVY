package fr.auvelia.Auvelia.Repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import fr.auvelia.Auvelia.Model.ActiviteCarte;

public interface ActiviteCarteRepository extends JpaRepository<ActiviteCarte, Long> {

	List<ActiviteCarte> findByNomContainingIgnoreCase(String motCle);

	List<ActiviteCarte> findByCategorieIgnoreCase(String categorie);

	List<ActiviteCarte> findByLieuContainingIgnoreCase(String lieu);

	List<ActiviteCarte> findByDateDebutBetween(LocalDateTime debut, LocalDateTime fin);
}