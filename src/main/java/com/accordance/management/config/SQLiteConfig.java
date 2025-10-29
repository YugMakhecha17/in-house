package com.accordance.management.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Bean;
import org.sqlite.SQLiteDataSource;
import javax.sql.DataSource;

/**
 * SQLite-specific configuration
 * Ensures proper initialization and connection handling
 */
@Configuration
public class SQLiteConfig {

    @Bean
    public DataSource dataSource() {
        SQLiteDataSource dataSource = new SQLiteDataSource();
        dataSource.setUrl("jdbc:sqlite:accordance.db");
        return dataSource;
    }
}