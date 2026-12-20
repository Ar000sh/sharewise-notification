package de.hsh.favs.sharewise.notification;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * The ShareWise notification service. Until the notification module of the modulith is
 * moved in it holds only the set-up of the service template (docs/MOVING.md).
 */
@SpringBootApplication
public class NotificationApplication {

	public static void main(String[] args) {
		SpringApplication.run(NotificationApplication.class, args);
	}

}
