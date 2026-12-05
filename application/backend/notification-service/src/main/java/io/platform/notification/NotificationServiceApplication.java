package io.platform.notification;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import jakarta.persistence.*;
import java.util.List;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@SpringBootApplication
public class NotificationServiceApplication {
    public static void main(String[] args) { SpringApplication.run(NotificationServiceApplication.class, args); }
}

@RestController
@RequestMapping("/api/notifications")
class NotificationController {
    private final NotificationRepository repository;
    NotificationController(NotificationRepository repository) { this.repository = repository; }

    @GetMapping List<NotificationEntity> all() { return repository.findAll(); }
    @GetMapping("/{id}") NotificationEntity one(@PathVariable Long id) {
        return repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
    @PostMapping @ResponseStatus(HttpStatus.CREATED) NotificationEntity create(@Valid @RequestBody NotificationRequest request) {
        return repository.save(new NotificationEntity(request.channel().trim().toUpperCase(java.util.Locale.ROOT), request.recipient().trim(), request.message().trim()));
    }
}

record NotificationRequest(@NotBlank @Size(max = 40) String channel, @NotBlank @Size(max = 254) String recipient, @NotBlank @Size(max = 500) String message) {}

@Entity
@Table(name = "notifications")
class NotificationEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    private String channel;
    private String recipient;
    @Column(length = 500) private String message;
    public NotificationEntity() {}
    NotificationEntity(String channel, String recipient, String message) { this.channel = channel; this.recipient = recipient; this.message = message; }
    public Long getId() { return id; }
    public String getChannel() { return channel; }
    public String getRecipient() { return recipient; }
    public String getMessage() { return message; }
}

interface NotificationRepository extends JpaRepository<NotificationEntity, Long> {}

@Configuration
class SecurityConfiguration {
    @Bean SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        return http.cors(Customizer.withDefaults())
            .csrf(csrf -> csrf.disable())
            .headers(headers -> headers.contentSecurityPolicy(csp -> csp.policyDirectives("default-src 'none'; frame-ancestors 'none'"))
                .frameOptions(frame -> frame.deny()))
            .authorizeHttpRequests(auth -> auth.requestMatchers("/api/**", "/actuator/health/**").permitAll().anyRequest().denyAll())
            .build();
    }
}
