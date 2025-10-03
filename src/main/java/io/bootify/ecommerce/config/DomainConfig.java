package io.bootify.ecommerce.config;

import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.transaction.annotation.EnableTransactionManagement;


@Configuration
@EntityScan("io.bootify.ecommerce.domain")
@EnableJpaRepositories("io.bootify.ecommerce.repos")
@EnableTransactionManagement
public class DomainConfig {
}
