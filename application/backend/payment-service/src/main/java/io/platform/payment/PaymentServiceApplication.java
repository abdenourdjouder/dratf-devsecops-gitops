package io.platform.payment;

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
public class PaymentServiceApplication {
    public static void main(String[] args) { SpringApplication.run(PaymentServiceApplication.class, args); }
}

@RestController
@RequestMapping("/api/payments")
class PaymentController {
    private final PaymentRepository repository;
    PaymentController(PaymentRepository repository) { this.repository = repository; }

    @GetMapping List<PaymentEntity> all() { return repository.findAll(); }
    @GetMapping("/{id}") PaymentEntity one(@PathVariable Long id) {
        return repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
    @PostMapping @ResponseStatus(HttpStatus.CREATED) PaymentEntity create(@Valid @RequestBody PaymentRequest request) {
        return repository.save(new PaymentEntity(request.memberId(), request.amount(), request.reference().trim()));
    }
}

record PaymentRequest(@NotNull @Positive Long memberId, @NotNull @Positive java.math.BigDecimal amount, @NotBlank @Size(max = 255) String reference) {}

@Entity
@Table(name = "payments")
class PaymentEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    private Long memberId;
    @Column(precision = 12, scale = 2) private java.math.BigDecimal amount;
    private String reference;
    public PaymentEntity() {}
    PaymentEntity(Long memberId, java.math.BigDecimal amount, String reference) { this.memberId = memberId; this.amount = amount; this.reference = reference; }
    public Long getId() { return id; }
    public Long getMemberId() { return memberId; }
    public java.math.BigDecimal getAmount() { return amount; }
    public String getReference() { return reference; }
}

interface PaymentRepository extends JpaRepository<PaymentEntity, Long> {}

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
