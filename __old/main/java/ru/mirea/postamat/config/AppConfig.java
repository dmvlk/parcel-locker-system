package ru.mirea.postamat.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.core.env.Environment;

import javax.sql.DataSource;

@Configuration
@ComponentScan(basePackages = "ru.mirea.postamat")
@PropertySource("classpath:database.properties")
public class AppConfig {

    @Bean(destroyMethod = "close")
    public DataSource dataSource(Environment env) {
        HikariConfig cfg = new HikariConfig();
        String host = env.getProperty("db.host", "localhost");
        String port = env.getProperty("db.port", "47287");
        String name = env.getProperty("db.name", "postamat_db");
        cfg.setJdbcUrl("jdbc:postgresql://" + host + ":" + port + "/" + name);
        cfg.setUsername(env.getProperty("db.user", "postgres"));
        cfg.setPassword(env.getProperty("db.password", "postgres"));
        cfg.setMaximumPoolSize(10);
        return new HikariDataSource(cfg);
    }
}