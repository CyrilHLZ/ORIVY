package fr.auvelia.Auvelia.Controller;

import java.util.List;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import fr.auvelia.Auvelia.DTO.PublicationDto;
import fr.auvelia.Auvelia.Service.FilService;

@RestController
@RequestMapping("/api/fil")
public class FilController {

    private final FilService filService;

    public FilController(FilService filService) {
        this.filService = filService;
    }

    // GET /api/fil?onglet=abonnements&page=0  (onglet par défaut : pour-toi)
    @GetMapping
    public List<PublicationDto> fil(@RequestParam(defaultValue = "pour-toi") String onglet,
                                    @RequestParam(defaultValue = "0") int page,
                                    @AuthenticationPrincipal Jwt jwt) {
        var publications = "abonnements".equals(onglet)
                ? filService.abonnements(Long.valueOf(jwt.getSubject()), page)
                : filService.pourToi(page);
        return publications.stream().map(PublicationDto::depuis).toList();
    }

    // GET /api/fil/membre/12 : les photos et vidéos postées par ce membre (page profil)
    @GetMapping("/membre/{id}")
    public List<PublicationDto> duMembre(@PathVariable Long id) {
        return filService.duMembre(id).stream().map(PublicationDto::depuis).toList();
    }
}
