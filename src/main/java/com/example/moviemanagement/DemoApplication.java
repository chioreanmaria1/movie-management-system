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
			System.out.println(">>> The application starts with the storage profile: " + profile.toUpperCase());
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
		System.out.println("          SELECT DATA STORAGE MODE                ");
		System.out.println("==================================================");
		System.out.println("1. In Memory (memory)");
		System.out.println("2. JSON Files (file)");
		System.out.println("3. MySQL Database (mysql)");
		System.out.print("Enter desired option [1, 2 or 3] (default: 2 - file): ");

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
							System.out.println("Unrecognized option ('\" + input + \"'). Using the default mode: file.");
						}
						return "file";
				}
			}
		} catch (Exception e) {
			System.out.println("Could not read the option from the console. Using the default mode: file.");
		}
		return "file";
	}
}
