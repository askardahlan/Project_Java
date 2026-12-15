package com.inventori.fnb.config;

import org.springframework.boot.ApplicationRunner;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.inventori.fnb.entity.Role;
import com.inventori.fnb.repository.RoleRepository;

@Configuration
public class UserBootstrap {
    private static final String[] DEFAULT_ROLES = {
            "ROLE_SUPER_ADMIN", "ROLE_HEAD_WAREHOUSE", "ROLE_PURCHASING", "ROLE_CASHIER",
            "ROLE_OPERATIONAL_MANAGER", "ROLE_USER"
    };

    @Bean
    @Order(Ordered.HIGHEST_PRECEDENCE + 10)
    ApplicationRunner seedRoles(RoleRepository roles) {
        return args -> {
            for (String roleName : DEFAULT_ROLES) {
                roles.findByName(roleName).orElseGet(() -> roles.save(new Role(roleName, roleName.substring(5))));
            }
        };
    }
}
