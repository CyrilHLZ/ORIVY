package fr.auvelia.Auvelia.Repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import fr.auvelia.Auvelia.Model.Utilisateur;

@Repository
public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {
    Optional<Utilisateur> findByEmail(String email);

    // Sans tenir compte des majuscules : « Toto@x.fr » trouve le compte « toto@x.fr »
    Optional<Utilisateur> findByEmailIgnoreCase(String email);
}
