package com.example.moviemanagement;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

@SpringBootApplication
public class DemoApplication {

	private static String[] savedArgs;
	private static ConfigurableApplicationContext context;
	private static String currentProfile = "file";
	private static volatile boolean restarting = false;  //impiedica sa pornesti mai multe thread uri de restart in acelasi tp daca apesi din greseala butonul de doua ori repede

	public static String getCurrentProfile() {
		return currentProfile;
	}

	public static boolean isRestarting() {
		return restarting;
	}

	public static void main(String[] args) {
		savedArgs = args;
		System.setProperty("spring.devtools.restart.enabled", "false");
		String profile = resolveInitialProfile(args);
		startContext(profile);  //se creeaza primul ApplicationContext si se protneste server web (Tomcat)
	}

	public static void switchProfileAsync(String newProfile) {
		if (newProfile == null || newProfile.isBlank()) {
			return;
		}
		String normalized = newProfile.trim().toLowerCase();
		if (normalized.equals(currentProfile) || restarting) {
			return;
		}

		restarting = true;
		Thread worker = new Thread(() -> {
			try {
				Thread.sleep(400);  //asteapta 400 milisecunde inainte sa inchida vechiul context, cand apesi buton ul. controller ul proneste thread ul si returneaaza imd redirect:/home; pauza ii da timp cererii curente si resppunsului de redirect sa apuce sa plece spre browser, inainte ca .close() sa opreasca serverul web
				ConfigurableApplicationContext oldCtx = context;
				if (oldCtx != null) {
					oldCtx.close();
				}
				startContext(normalized);
			} catch (InterruptedException e) {  //.sleep poate fi "trezit" cu forta inainte sa treace cele 400 ms daca alt thread il intrerupe
				Thread.currentThread().interrupt();
			} finally {  //ruleaza mereu la final indiferent daca a fost o exceptie sau nu
				restarting = false;  //ca sa poti modifica profilul din nou
			}
		}, "profile-switch-thread");

		//thread daemon: fir de executie de fundal care nu tine programul deschis daca toate thread urile non-daemon s au terminat

		worker.setDaemon(false);//facem thread ul nostru sa nu fie daemon->cat timp el ruleaza, nu se opreste rularea procesului

		worker.start();
	}

	private static void startContext(String profile) {
		currentProfile = profile;
		SpringApplication app = new SpringApplication(DemoApplication.class);
		app.setAdditionalProfiles(profile);
		System.out.println(">>> Starting application with storage profile: " + profile.toUpperCase());
		context = app.run(savedArgs != null ? savedArgs : new String[0]);
	}

	private static String resolveInitialProfile(String[] args) {
		if (args != null) {
			for (String arg : args) {
				if (arg.startsWith("--spring.profiles.active=")) {
					return arg.substring("--spring.profiles.active=".length()).trim().toLowerCase();
				}
			}
		}

		String sysProp = System.getProperty("spring.profiles.active");
		if (sysProp != null && !sysProp.isBlank()) {
			return sysProp.trim().toLowerCase();
		}

		return "file";
	}
}
