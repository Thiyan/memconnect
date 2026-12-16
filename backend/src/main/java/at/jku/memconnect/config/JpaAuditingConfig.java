package at.jku.memconnect.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/** Fills createdAt / updatedAt in BaseEntity automatically. */
@Configuration
@EnableJpaAuditing
public class JpaAuditingConfig {
}
