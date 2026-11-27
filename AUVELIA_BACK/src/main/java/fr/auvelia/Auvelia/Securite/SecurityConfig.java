package fr.auvelia.Auvelia.Securite;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    SecurityFilterChain apiSecurity(HttpSecurity http) throws Exception {
        return http
                // Pas de cookie de session : le jeton suffit, donc pas de risque CSRF
                .csrf(csrf -> csrf.disable())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // Reprend les règles CORS de WebConfig
                .cors(Customizer.withDefaults())
                .headers(h -> h.frameOptions(f -> f.deny())
                               .contentTypeOptions(Customizer.withDefaults()))


                .authorizeHttpRequests(auth -> auth
                        // Public
                        .requestMatchers(HttpMethod.POST, "/api/utilisateurs/inscription", "/api/utilisateurs/connexion", "/api/utilisateurs/deconnexion").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/carte", "/api/carte/**", "/api/categories", "/api/points-interet/**", "/api/activites/**",
                                "/api/promenades/**", "/api/sorties/**", "/api/notes", "/api/*/*/commentaires", "/api/fichiers/**").permitAll()
                        // Admin
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        // Se désabonner / débloquer : tout membre connecté (AVANT la règle admin, la 1re qui correspond gagne)
                        .requestMatchers(HttpMethod.DELETE, "/api/utilisateurs/*/abonnement").authenticated()
                        .requestMatchers(HttpMethod.DELETE, "/api/utilisateurs/*/blocage").authenticated()
                        .requestMatchers(HttpMethod.DELETE, "/api/utilisateurs/**").hasRole("ADMIN")
                        .requestMatchers("/api/points-interet/**", "/api/activites/**", "/api/promenades/**").hasRole("ADMIN")
                        // Catégories : lecture publique (ci-dessus), écriture réservée à l'admin
                        .requestMatchers(HttpMethod.POST, "/api/categories").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/categories/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/categories/**").hasRole("ADMIN")
                        // Signalements : tout membre en envoie (POST), seul l'admin les lit et les traite
                        .requestMatchers(HttpMethod.GET, "/api/signalements").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/signalements/**").hasRole("ADMIN")
                        // Suggestions (lieu à ajouter, idée) : même règle
                        .requestMatchers(HttpMethod.GET, "/api/suggestions").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/suggestions/**").hasRole("ADMIN")
                        // Tout le reste : il faut être connecté
                        .anyRequest().authenticated())
                // Lit l'en-tête « Authorization: Bearer … » et vérifie le jeton
                .oauth2ResourceServer(o -> o.bearerTokenResolver(new CookieBearerTokenResolver())
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(convertisseurRoles())))
                .build();
    }

    // "role": "admin" dans le jeton  →  droit ROLE_ADMIN pour Spring
    private JwtAuthenticationConverter convertisseurRoles() {
        JwtAuthenticationConverter convertisseur = new JwtAuthenticationConverter();
        convertisseur.setJwtGrantedAuthoritiesConverter(jwt -> {
            String role = jwt.getClaimAsString("role");
            return role == null
                    ? List.of()
                    : List.of(new SimpleGrantedAuthority("ROLE_" + role.toUpperCase()));
        });
        return convertisseur;
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
