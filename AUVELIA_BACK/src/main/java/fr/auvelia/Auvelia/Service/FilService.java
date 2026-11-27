package fr.auvelia.Auvelia.Service;

import java.util.List;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import fr.auvelia.Auvelia.Model.PhotoSortie;
import fr.auvelia.Auvelia.Repository.AbonnementRepository;
import fr.auvelia.Auvelia.Repository.PhotoSortieRepository;

@Service
public class FilService {

    private static final int PAR_PAGE = 10;

    private final PhotoSortieRepository photoSortieRepository;
    private final AbonnementRepository abonnementRepository;

    public FilService(PhotoSortieRepository photoSortieRepository, AbonnementRepository abonnementRepository) {
        this.photoSortieRepository = photoSortieRepository;
        this.abonnementRepository = abonnementRepository;
    }

    public List<PhotoSortie> pourToi(int page) {
        return photoSortieRepository.findAllByOrderByDateAjoutDesc(PageRequest.of(page, PAR_PAGE));
    }

    // Tout ce qu'un membre a posté dans les albums, du plus récent au plus ancien (page profil)
    public List<PhotoSortie> duMembre(Long membreId) {
        return photoSortieRepository.findByAuteurIdOrderByDateAjoutDesc(membreId);
    }

    public List<PhotoSortie> abonnements(Long moi, int page) {
        List<Long> suivis = abonnementRepository.findByAbonneId(moi).stream()
                .map((a) -> a.getSuivi().getId()).toList();
        if (suivis.isEmpty()) return List.of();   // « IN () » vide : on évite la requête
        Pageable pageable = PageRequest.of(page, PAR_PAGE);
        return photoSortieRepository.findByAuteurIdInOrderByDateAjoutDesc(suivis, pageable);
    }
}
