package de.hsh.favs.sharewise.notification.web;

import de.hsh.favs.sharewise.notification.application.NotificationService;
import de.hsh.favs.sharewise.notification.domain.NotificationId;
import de.hsh.favs.sharewise.notification.domain.UserId;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * The caller's inbox: list, mark one read, mark all read. Every call is about the
 * caller's own entries.
 */
@RestController
class NotificationController {

	private final NotificationService notifications;

	NotificationController(NotificationService notifications) {
		this.notifications = notifications;
	}

	@GetMapping("/notifications")
	NotificationListResponse list(@AuthenticationPrincipal UserId caller,
			@RequestParam(defaultValue = "false") boolean unread,
			@RequestParam(defaultValue = "10") @Min(1) @Max(50) int limit) {
		return NotificationListResponse.of(notifications.list(caller, unread, limit));
	}

	@PostMapping("/notifications/read-all")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	void markAllRead(@AuthenticationPrincipal UserId caller) {
		notifications.markAllRead(caller);
	}

	@PostMapping("/notifications/{notificationId}/read")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	void markRead(@AuthenticationPrincipal UserId caller, @PathVariable UUID notificationId) {
		notifications.markRead(new NotificationId(notificationId), caller);
	}

}
