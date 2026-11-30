package com.example.moviemanagement;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

class DemoApplicationTests {

	@SpringBootTest
	@ActiveProfiles("file")
	@Nested
	class FileProfileTest {
		@Test
		void contextLoads() {
		}
	}

	@SpringBootTest
	@ActiveProfiles("memory")
	@Nested
	class MemoryProfileTest {
		@Test
		void contextLoads() {
		}
	}
}
