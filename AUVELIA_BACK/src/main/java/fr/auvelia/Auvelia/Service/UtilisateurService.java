package fr.auvelia.Auvelia.Service;

import java.io.IOException;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import fr.auvelia.Auvelia.DTO.InscriptionDto;
import fr.auvelia.Auvelia.Model.Utilisateur;
import fr.auvelia.Auvelia.Repository.UtilisateurRepository;

@Service
public class UtilisateurService {

    private static final String ROLE_UTILISATEUR = "utilisateur";

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;
    private final FichierService fichierService;
    private final LimiteurConnexion limiteur;

    public UtilisateurService(UtilisateurRepository utilisateurRepository, PasswordEncoder passwordEncoder,
                              FichierService fichierService, LimiteurConnexion limiteur) {
        this.utilisateurRepository = utilisateurRepository;
        this.passwordEncoder = passwordEncoder;
        this.fichierService = fichierService;
        this.limiteur = limiteur;
    }

    public Utilisateur creerUtilisateur(InscriptionDto inscription) {
        String email = normaliser(inscription.email());
        if (utilisateurRepository.findByEmailIgnoreCase(email).isPresent()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Un compte existe déjà avec cet email.");
        }
        validerMotDePasse(inscription.motDePasse());

        // Un objet NEUF (id = null) : save() crée forcément un compte, il ne peut pas en écraser un
        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setPrenom(inscription.prenom().trim());
        utilisateur.setNom(inscription.nom().trim());
        utilisateur.setVille(inscription.ville() == null || inscription.ville().isBlank() ? null : inscription.ville().trim());
        utilisateur.setEmail(email);
        utilisateur.setRole(ROLE_UTILISATEUR);
        utilisateur.setMotDePasse(passwordEncoder.encode(inscription.motDePasse()));
        return utilisateurRepository.save(utilisateur);
    }

    // « Toto@X.fr » et « toto@x.fr » sont la même adresse : on range toujours la version minuscule
    private static String normaliser(String email) {
        return email == null ? "" : email.trim().toLowerCase();
    }

    public Utilisateur authentifierUtilisateur(String email, String motDePasse) {
        String cle = normaliser(email);
        limiteur.verifier(cle);   // 429 si cet e-mail a trop échoué récemment

        // Même message si l'e-mail n'existe pas ou si le mot de passe est faux : on ne révèle rien
        // (IgnoreCase : les anciens comptes créés avec des majuscules restent joignables)
        Utilisateur utilisateur = utilisateurRepository.findByEmailIgnoreCase(cle).orElse(null);
        if (utilisateur == null || motDePasse == null || !passwordEncoder.matches(motDePasse, utilisateur.getMotDePasse())) {
            limiteur.echec(cle);
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Email ou mot de passe incorrect.");
        }
        limiteur.succes(cle);
        return utilisateur;
    }


    public List<Utilisateur> getAllUtilisateurs() {
        return utilisateurRepository.findAll();
    }

    public Utilisateur getUtilisateur(Long id) {
        return trouverUtilisateur(id);
    }

    public Utilisateur modifierUtilisateur(Long id, Utilisateur utilisateur) {
        Utilisateur utilisateurExistant = trouverUtilisateur(id);
        // Email, mot de passe et rôle ne se modifient pas par ce formulaire
        utilisateurExistant.setNom(utilisateur.getNom());
        utilisateurExistant.setPrenom(utilisateur.getPrenom());
        utilisateurExistant.setDateDeNaissance(utilisateur.getDateDeNaissance());
        utilisateurExistant.setNumeroTelephone(utilisateur.getNumeroTelephone());
        utilisateurExistant.setAdresse(utilisateur.getAdresse());
        utilisateurExistant.setVille(utilisateur.getVille());
        utilisateurExistant.setCodePostal(utilisateur.getCodePostal());
        utilisateurExistant.setPays(utilisateur.getPays());
        utilisateurExistant.setBio(utilisateur.getBio());
        return utilisateurRepository.save(utilisateurExistant);
    }

    private Utilisateur trouverUtilisateur(Long id) {
        return utilisateurRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Utilisateur introuvable."));
    }

    private void validerMotDePasse(String motDePasse) {
        if (motDePasse == null || motDePasse.length() < 8) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le mot de passe doit contenir au moins 8 caractères.");
        } else if (!motDePasse.matches(".*[A-Z].*")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le mot de passe doit contenir au moins une lettre majuscule.");
        } else if (!motDePasse.matches(".*[a-z].*")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le mot de passe doit contenir au moins une lettre minuscule.");
        } else if (!motDePasse.matches(".*\\d.*")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le mot de passe doit contenir au moins un chiffre.");
        } else if (!motDePasse.matches(".*[!@#$%^&*()].*")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le mot de passe doit contenir au moins un caractère spécial (!@#$%^&*()).");
        }
    }

    public void changerMotDePasse(Long id, String ancien, String nouveau) {
        Utilisateur utilisateur = trouverUtilisateur(id);
        verifierMotDePasseActuel(utilisateur, ancien);
        validerMotDePasse(nouveau);   // mêmes règles qu'à l'inscription
        utilisateur.setMotDePasse(passwordEncoder.encode(nouveau));
        utilisateurRepository.save(utilisateur);
    }

    public Utilisateur changerEmail(Long id, String motDePasse, String nouvelEmail) {
        Utilisateur utilisateur = trouverUtilisateur(id);
        verifierMotDePasseActuel(utilisateur, motDePasse);
        String email = normaliser(nouvelEmail);
        if (utilisateurRepository.findByEmailIgnoreCase(email).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Un compte existe déjà avec cet email.");
        }
        utilisateur.setEmail(email);
        return utilisateurRepository.save(utilisateur);
    }

    private void verifierMotDePasseActuel(Utilisateur utilisateur, String motDePasse) {
        if (motDePasse == null || !passwordEncoder.matches(motDePasse, utilisateur.getMotDePasse())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Mot de passe actuel incorrect.");
        }
    }

    public Utilisateur changerPhoto(Long id, MultipartFile fichier) throws IOException {
        Utilisateur utilisateur = trouverUtilisateur(id);
        utilisateur.setPhotoUrl(fichierService.enregistrerImage(fichier, "avatars", "avatar-" + id));
        return utilisateurRepository.save(utilisateur);
    }
}
