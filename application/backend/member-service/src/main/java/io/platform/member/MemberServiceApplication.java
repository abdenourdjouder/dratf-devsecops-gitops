package io.platform.member;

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
public class MemberServiceApplication {
    public static void main(String[] args) { SpringApplication.run(MemberServiceApplication.class, args); }
}

@RestController
@RequestMapping("/api/members")
class MemberController {
    private final MemberRepository repository;
    MemberController(MemberRepository repository) { this.repository = repository; }

    @GetMapping List<MemberEntity> all() { return repository.findAll(); }
    @GetMapping("/{id}") MemberEntity one(@PathVariable Long id) {
        return repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
    @PostMapping @ResponseStatus(HttpStatus.CREATED) MemberEntity create(@Valid @RequestBody MemberRequest request) {
        return repository.save(new MemberEntity(request.name().trim(), request.email().trim().toLowerCase(java.util.Locale.ROOT)));
    }
}

record MemberRequest(@NotBlank @Size(max = 100) String name, @NotBlank @Email @Size(max = 254) String email) {}

@Entity
@Table(name = "members")
class MemberEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    private String name;
    private String email;
    public MemberEntity() {}
    MemberEntity(String name, String email) { this.name = name; this.email = email; }
    public Long getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
}

interface MemberRepository extends JpaRepository<MemberEntity, Long> {}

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
