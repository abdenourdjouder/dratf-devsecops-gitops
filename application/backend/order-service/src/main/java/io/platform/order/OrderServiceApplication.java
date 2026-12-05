package io.platform.order;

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
public class OrderServiceApplication {
    public static void main(String[] args) { SpringApplication.run(OrderServiceApplication.class, args); }
}

@RestController
@RequestMapping("/api/orders")
class OrderController {
    private final OrderRepository repository;
    OrderController(OrderRepository repository) { this.repository = repository; }

    @GetMapping List<OrderEntity> all() { return repository.findAll(); }
    @GetMapping("/{id}") OrderEntity one(@PathVariable Long id) {
        return repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
    @PostMapping @ResponseStatus(HttpStatus.CREATED) OrderEntity create(@Valid @RequestBody OrderRequest request) {
        return repository.save(new OrderEntity(request.memberId(), request.product().trim(), request.quantity()));
    }
}

record OrderRequest(@NotNull @Positive Long memberId, @NotBlank @Size(max = 255) String product, @NotNull @Positive Integer quantity) {}

@Entity
@Table(name = "orders")
class OrderEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    private Long memberId;
    private String product;
    private Integer quantity;
    public OrderEntity() {}
    OrderEntity(Long memberId, String product, Integer quantity) { this.memberId = memberId; this.product = product; this.quantity = quantity; }
    public Long getId() { return id; }
    public Long getMemberId() { return memberId; }
    public String getProduct() { return product; }
    public Integer getQuantity() { return quantity; }
}

interface OrderRepository extends JpaRepository<OrderEntity, Long> {}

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
