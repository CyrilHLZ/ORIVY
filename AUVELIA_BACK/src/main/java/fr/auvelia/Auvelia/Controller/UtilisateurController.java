package fr.auvelia.Auvelia.Controller;

import java.io.IOException;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import org.springframework.http.HttpHeaders;

import fr.auvelia.Auvelia.DTO.ChangementEmailDto;
import fr.auvelia.Auvelia.DTO.ChangementMotDePasseDto;
import fr.auvelia.Auvelia.DTO.InscriptionDto;
import fr.auvelia.Auvelia.DTO.SuppressionCompteDto;
import fr.auvelia.Auvelia.DTO.UtilisateurPriveeDto;
import fr.auvelia.Auvelia.DTO.UtilisateurPublicDto;
import fr.auvelia.Auvelia.Model.Utilisateur;
import fr.auvelia.Auvelia.Securite.CookieJeton;
import fr.auvelia.Auvelia.Service.JetonService;
import fr.auvelia.Auvelia.Service.SuppressionCompteService;
import fr.auvelia.Auvelia.Service.UtilisateurService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/utilisateurs")
public class UtilisateurController {

    private final UtilisateurService utilisateurService;
    private final JetonService jetonService;
    private final SuppressionCompteService suppressionCompteService;
    private final CookieJeton cookieJeton;

    public UtilisateurController(UtilisateurService utilisateurService, JetonService jetonService,
                                 SuppressionCompteService suppressionCompteService, CookieJeton cookieJeton) {
        this.utilisateurService = utilisateurService;
        this.jetonService = jetonService;
        this.suppressionCompteService = suppressionCompteService;
        this.cookieJeton = cookieJeton;
    }

    @PostMapping("/inscription")
    @ResponseStatus(HttpStatus.CREATED)
    public UtilisateurPriveeDto inscription(@Valid @RequestBody InscriptionDto inscription) {
        return UtilisateurPriveeDto.depuis(utilisateurService.creerUtilisateur(inscription));
    }

    @PutMapping("/{id}")
    public UtilisateurPriveeDto modifierUtilisateur(@PathVariable Long id, @RequestBody Utilisateur utilisateur,
                                             @AuthenticationPrincipal Jwt jwt) {
        if (!estLuiMemeOuAdmin(id, jwt)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Tu ne peux modifier que ton propre profil.");
        }
        return UtilisateurPriveeDto.depuis(utilisateurService.modifierUtilisateur(id, utilisateur));
    }


    @PostMapping("/connexion")
    public UtilisateurPriveeDto connexion(@RequestBody Utilisateur identifiants, HttpServletResponse reponse) {
        Utilisateur utilisateur = utilisateurService.authentifierUtilisateur(identifiants.getEmail(), identifiants.getMotDePasse());
        String jeton = jetonService.generateToken(utilisateur);
        reponse.addHeader(HttpHeaders.SET_COOKIE, cookieJeton.creer(jeton).toString());   // jeton posé dans le cookie HttpOnly
        return UtilisateurPriveeDto.depuis(utilisateur);                                   // plus de jeton dans le corps
    }

    @PostMapping("/deconnexion")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deconnexion(HttpServletResponse reponse) {
        reponse.addHeader(HttpHeaders.SET_COOKIE, cookieJeton.effacer().toString());
    }

    @GetMapping
    public List<UtilisateurPublicDto> getAllUtilisateurs() {
        return utilisateurService.getAllUtilisateurs().stream().map(UtilisateurPublicDto::depuis).toList();
    }

    // L'appelant est-il ce membre, ou un admin ? (pour voir tout le profil, ou le modifier)
    private boolean estLuiMemeOuAdmin(Long id, Jwt jwt) {
        boolean estAdmin = "admin".equalsIgnoreCase(jwt.getClaimAsString("role"));
        boolean estProprietaire = jwt.getSubject().equals(id.toString());
        return estAdmin || estProprietaire;
    }

    @GetMapping("/{id}")
    public Object getUtilisateur(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        Utilisateur utilisateur = utilisateurService.getUtilisateur(id);
        if (estLuiMemeOuAdmin(id, jwt)) {
            return UtilisateurPriveeDto.depuis(utilisateur);
        }
        return UtilisateurPublicDto.depuis(utilisateur);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimerUtilisateur(@PathVariable Long id) {
        suppressionCompteService.supprimerParAdmin(id);
    }

    // POST et pas DELETE : on envoie le mot de passe dans le corps de la requête
    @PostMapping("/moi/suppression")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimerMonCompte(@RequestBody SuppressionCompteDto demande, @AuthenticationPrincipal Jwt jwt) {
        suppressionCompteService.supprimerMonCompte(Long.valueOf(jwt.getSubject()), demande.motDePasse());
    }

    @PutMapping("/moi/mot-de-passe")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changerMotDePasse(@RequestBody ChangementMotDePasseDto demande, @AuthenticationPrincipal Jwt jwt) {
        utilisateurService.changerMotDePasse(Long.valueOf(jwt.getSubject()),
                demande.ancienMotDePasse(), demande.nouveauMotDePasse());
    }

    // Envoi d'une photo de profil (formulaire « multipart », champ « photo »)
    @PostMapping("/moi/photo")
    public UtilisateurPriveeDto changerPhoto(@RequestParam("photo") MultipartFile photo, @AuthenticationPrincipal Jwt jwt) throws IOException {
        return UtilisateurPriveeDto.depuis(utilisateurService.changerPhoto(Long.valueOf(jwt.getSubject()), photo));
    }

    @PutMapping("/moi/email")
    public UtilisateurPriveeDto changerEmail(@Valid @RequestBody ChangementEmailDto demande, @AuthenticationPrincipal Jwt jwt) {
        return UtilisateurPriveeDto.depuis(utilisateurService.changerEmail(Long.valueOf(jwt.getSubject()),
                demande.motDePasse(), demande.nouvelEmail()));
    }
}
