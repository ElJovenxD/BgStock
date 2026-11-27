package com.bgstock;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
		"spring.mongodb.uri=mongodb://localhost:27017/bgstock_test",
		"security.jwt.secret=test-secret-key-for-bgstock-tests-1234567890",
		"security.admin.init-enabled=false"
})
class BgstockApplicationTests {

	@Test
	void contextLoads() {
	}

}
