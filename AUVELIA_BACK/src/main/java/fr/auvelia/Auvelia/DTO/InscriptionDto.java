package fr.auvelia.Auvelia.DTO;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/*
 * Ce que le formulaire d'inscription a le droit d'envoyer, et RIEN d'autre.
 * Un « id », un « role » ou une « photoUrl » ajoutés à la main dans la requête sont ignorés :
 * ils n'existent pas ici, donc Jackson ne peut pas les remplir (avant, recevoir l'entité
 * Utilisateur permettait d'envoyer "id": 1 et d'écraser le compte n°1).
 */
public record InscriptionDto(
        @NotBlank(message = "Le prénom est obligatoire.")
        @Size(max = 50, message = "Le prénom est trop long.")
        String prenom,
        @NotBlank(message = "Le nom est obligatoire.")
        @Size(max = 50, message = "Le nom est trop long.")
        String nom,
        @Size(max = 100, message = "La ville est trop longue.")
        String ville,
        @NotBlank(message = "L'email est obligatoire.")
        @Email(message = "L'email n'est pas valide.")
        String email,
        String motDePasse) {
}
