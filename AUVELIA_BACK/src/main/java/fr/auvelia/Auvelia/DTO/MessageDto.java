package fr.auvelia.Auvelia.DTO;

import java.time.LocalDateTime;

import fr.auvelia.Auvelia.Model.Message;

public record MessageDto(Long id, Long expediteurId, String contenu, LocalDateTime dateEnvoi, boolean lu) {

    public static MessageDto depuis(Message m) {
        return new MessageDto(m.getId(), m.getExpediteur().getId(), m.getContenu(), m.getDateEnvoi(), m.isLu());
    }
}
