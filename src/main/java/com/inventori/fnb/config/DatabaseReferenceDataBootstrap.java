package com.inventori.fnb.config;

import org.springframework.boot.ApplicationRunner;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class DatabaseReferenceDataBootstrap {
    private final JdbcTemplate jdbc;

    public DatabaseReferenceDataBootstrap(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Component
    @Order(Ordered.HIGHEST_PRECEDENCE)
    static class ReferenceDataRunner implements ApplicationRunner {
        private final DatabaseReferenceDataBootstrap data;

        ReferenceDataRunner(DatabaseReferenceDataBootstrap data) {
            this.data = data;
        }

        @Override
        public void run(org.springframework.boot.ApplicationArguments args) {
            data.ensureReferenceData();
        }
    }

    private void ensureReferenceData() {
        insertCategory("RAW_MATERIAL", "Bahan Baku");
        insertCategory("PACKAGING", "Kemasan");
        insertCategory("FINISHED_GOOD", "Barang Jadi");
        insertUnit("KG", "Kilogram");
        insertUnit("G", "Gram");
        insertUnit("Liter", "Liter");
        insertUnit("ML", "Mililiter");
        insertUnit("Pcs", "Pcs");
        insertUnit("Porsi", "Porsi");
    }

    private void insertCategory(String code, String name) {
        jdbc.update("INSERT IGNORE INTO categories (code, name) VALUES (?, ?)", code, name);
    }

    private void insertUnit(String code, String name) {
        jdbc.update("INSERT IGNORE INTO units (code, name) VALUES (?, ?)", code, name);
    }
}
