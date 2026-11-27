package fr.auvelia.Auvelia.Repository;

import org.springframework.data.jpa.repository.JpaRepository;

import fr.auvelia.Auvelia.Model.Promenade;

public interface PromenadeRepository extends JpaRepository<Promenade, Long> {
}