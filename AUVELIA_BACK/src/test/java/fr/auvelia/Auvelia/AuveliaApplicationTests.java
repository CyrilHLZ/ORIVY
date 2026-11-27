package fr.auvelia.Auvelia;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;


// Profil "test" : base H2 en mémoire, jamais la vraie base PostgreSQL de .env
@SpringBootTest(classes = AuveliaApplication.class)
@ActiveProfiles("test")
class AuveliaApplicationTests {

	@Test
	void contextLoads() {
	}

}
