package com.inventori.fnb.config;

import org.springframework.boot.ApplicationRunner;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.beans.factory.annotation.Value;

import com.inventori.fnb.entity.Role;
import com.inventori.fnb.repository.RoleRepository;
import com.inventori.fnb.repository.UserRepository;
import com.inventori.fnb.service.UserAdministrationService;

@Configuration
public class UserBootstrap {
    private static final String[] DEFAULT_ROLES = {
            "ROLE_SUPER_ADMIN", "ROLE_HEAD_WAREHOUSE", "ROLE_PURCHASING", "ROLE_CASHIER",
            "ROLE_OPERATIONAL_MANAGER", "ROLE_SUPPLIER", "ROLE_USER"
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

    @Bean
    @Order(Ordered.HIGHEST_PRECEDENCE + 20)
    ApplicationRunner seedDemoAdministrator(UserRepository users, RoleRepository roles,
                                             UserAdministrationService administration,
                                             @Value("${app.demo.username:demo}") String username,
                                             @Value("${app.demo.password:Demo12345!}") String password) {
        return args -> {
            if (users.existsByUsername(username)) return;
            Role admin = roles.findByName("ROLE_SUPER_ADMIN")
                    .orElseThrow(() -> new IllegalStateException("Role Super Admin belum tersedia."));
            administration.createUser(username, password, admin.getId());
        };
    }
}
