package com.znsk.bastidoor;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@Import(TestcontainersConfiguration.class)
@SpringBootTest(properties = "bastidoor.seguranca.senha=senha-de-teste")
class BastidoorApplicationTests {

	@Test
	void contextLoads() {
	}

}
