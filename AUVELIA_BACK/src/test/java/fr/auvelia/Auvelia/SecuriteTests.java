package fr.auvelia.Auvelia;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

/* Inscription, connexion et protection des routes (P1 : sécurité) */
class SecuriteTests extends TestApi {

    @Test
    void unMembreInscritPeutSeConnecterEtVoirSonProfil() throws Exception {
        Membre alice = nouveauMembre("Alice");
        mockMvc.perform(en(alice, get("/api/utilisateurs/" + alice.id())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.prenom").value("Alice"));
    }

    @Test
    void unMauvaisMotDePasseEstRefuse() throws Exception {
        nouveauMembre("Bob");
        mockMvc.perform(post("/api/utilisateurs/connexion").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"personne@test.fr\",\"motDePasse\":\"Faux123!\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void unIdEnvoyeALInscriptionNePeutPasEcraserUnCompte() throws Exception {
        Membre victime = nouveauMembre("Victime");
        // Le pirate glisse l'id de la victime (et un rôle admin) dans sa propre inscription
        String json = """
                {"id":%d,"role":"admin","prenom":"Pirate","nom":"Test","email":"pirate-%d@test.fr","motDePasse":"%s"}"""
                .formatted(victime.id(), victime.id(), MOT_DE_PASSE);
        mockMvc.perform(post("/api/utilisateurs/inscription").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(org.hamcrest.Matchers.not((int) victime.id())))
                .andExpect(jsonPath("$.role").value("utilisateur"));
        // Le compte de la victime n'a pas bougé
        mockMvc.perform(en(victime, get("/api/utilisateurs/" + victime.id())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.prenom").value("Victime"));
    }

    @Test
    void lEmailNeDependPasDesMajuscules() throws Exception {
        String email = "Majuscules-" + java.util.UUID.randomUUID() + "@Test.fr";
        mockMvc.perform(post("/api/utilisateurs/inscription").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"prenom\":\"Max\",\"nom\":\"Test\",\"email\":\"%s\",\"motDePasse\":\"%s\"}".formatted(email, MOT_DE_PASSE)))
                .andExpect(status().isCreated());
        // Même adresse en minuscules : refusée à l'inscription, acceptée à la connexion
        mockMvc.perform(post("/api/utilisateurs/inscription").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"prenom\":\"Max\",\"nom\":\"Test\",\"email\":\"%s\",\"motDePasse\":\"%s\"}".formatted(email.toLowerCase(), MOT_DE_PASSE)))
                .andExpect(status().isBadRequest());
        mockMvc.perform(post("/api/utilisateurs/connexion").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"%s\",\"motDePasse\":\"%s\"}".formatted(email.toLowerCase(), MOT_DE_PASSE)))
                .andExpect(status().isOk());
    }

    @Test
    void unMotDePasseTropFaibleEstRefuseALInscription() throws Exception {
        mockMvc.perform(post("/api/utilisateurs/inscription").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"prenom\":\"Zoe\",\"nom\":\"Test\",\"email\":\"zoe@test.fr\",\"motDePasse\":\"abc\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void sansJetonLesRoutesPriveesSontFermees() throws Exception {
        mockMvc.perform(get("/api/messages")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/favoris")).andExpect(status().isUnauthorized());
    }

    @Test
    void unFauxJetonEstRefuse() throws Exception {
        mockMvc.perform(get("/api/messages").header("Authorization", "Bearer pas.un.vrai.jeton"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void laCarteEtLesSortiesSontPubliques() throws Exception {
        mockMvc.perform(get("/api/carte")).andExpect(status().isOk());
        mockMvc.perform(get("/api/sorties")).andExpect(status().isOk());
    }

    @Test
    void unMembreNePeutPasLireLesSignalements() throws Exception {
        Membre claire = nouveauMembre("Claire");
        mockMvc.perform(en(claire, get("/api/signalements"))).andExpect(status().isForbidden());
    }
}
