package fr.auvelia.Auvelia.DTO;

import fr.auvelia.Auvelia.Model.Utilisateur;

public record UtilisateurPublicDto(Long id, String prenom, String nom, String ville, String bio, String photoUrl) {

    public static UtilisateurPublicDto depuis(Utilisateur u) {
        return new UtilisateurPublicDto(u.getId(), u.getPrenom(), u.getNom(), u.getVille(), u.getBio(), u.getPhotoUrl());
    }
}

