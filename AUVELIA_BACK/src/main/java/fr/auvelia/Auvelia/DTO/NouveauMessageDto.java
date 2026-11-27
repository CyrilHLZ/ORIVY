package fr.auvelia.Auvelia.DTO;

// Ce que le front envoie pour écrire à un membre : { "message": "…" }
public record NouveauMessageDto(String message) {
}
