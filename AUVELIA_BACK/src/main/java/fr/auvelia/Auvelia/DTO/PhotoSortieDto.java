package fr.auvelia.Auvelia.DTO;

import java.time.LocalDateTime;

import fr.auvelia.Auvelia.Model.PhotoSortie;


public record PhotoSortieDto(Long id, String url, UtilisateurPublicDto auteur, LocalDateTime dateAjout) {

    public static PhotoSortieDto depuis(PhotoSortie p) {
        return new PhotoSortieDto(p.getId(), p.getUrl(), UtilisateurPublicDto.depuis(p.getAuteur()), p.getDateAjout());
    }
}
