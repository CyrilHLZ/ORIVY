package fr.auvelia.Auvelia.DTO;

import java.time.LocalDateTime;

import fr.auvelia.Auvelia.Model.Favori;

public record FavoriDto(String cibleType, Long cibleId, LocalDateTime dateAjout) {

    public static FavoriDto depuis(Favori f) {
        return new FavoriDto(f.getCibleType(), f.getCibleId(), f.getDateAjout());
    }
}
