package com.example.moviemanagement;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.Scanner;

@SpringBootApplication
public class DemoApplication {

	public static void main(String[] args) {
		System.setProperty("spring.devtools.restart.enabled", "false");
		String profile = resolveStorageProfile(args);

		SpringApplication app = new SpringApplication(DemoApplication.class);
		if (profile != null && !profile.isEmpty()) {
			app.setAdditionalProfiles(profile);
			System.out.println(">>> Aplicația pornește cu profilul de stocare: " + profile.toUpperCase());
		}
		app.run(args);
	}

	private static String resolveStorageProfile(String[] args) {
		for (String arg : args) {
			if (arg.startsWith("--spring.profiles.active=")) {
				return arg.substring("--spring.profiles.active=".length());
			}
		}

		String sysProp = System.getProperty("spring.profiles.active");
		if (sysProp != null && !sysProp.isBlank()) {
			return sysProp;
		}

		System.out.println("==================================================");
		System.out.println("    SELECTAȚI MODUL DE STOCARE A DATELOR         ");
		System.out.println("==================================================");
		System.out.println("1. În Memorie (memory)");
		System.out.println("2. În Fișiere JSON (file)");
		System.out.println("3. Bază de Date MySQL (mysql)");
		System.out.print("Introduceți opțiunea dorită [1, 2 sau 3] (implicit: 2 - file): ");

		try {
			Scanner scanner = new Scanner(System.in);
			if (scanner.hasNextLine()) {
				String input = scanner.nextLine().trim();
				switch (input) {
					case "1":
						return "memory";
					case "2":
						return "file";
					case "3":
						return "mysql";
					default:
						if (!input.isEmpty()) {
							System.out.println("Opțiune nerecunoscută ('" + input + "'). Se folosește modul implicit: file.");
						}
						return "file";
				}
			}
		} catch (Exception e) {
			System.out.println("Nu s-a putut citi opțiunea din consolă. Se folosește modul implicit: file.");
		}
		return "file";
	}
}
