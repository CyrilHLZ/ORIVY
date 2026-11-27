package fr.auvelia.Auvelia.DTO;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record ChangementEmailDto(
        String motDePasse,
        @NotBlank(message = "L'email est obligatoire.")
        @Email(message = "L'email n'est pas valide.")
        String nouvelEmail) {
}


