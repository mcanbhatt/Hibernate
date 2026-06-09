package com.epam.hibernate.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.sql.DataSource;
import java.util.Properties;

/**
 * PostgreSQL Database Configuration
 *
 * This configuration class provides manual setup for PostgreSQL database.
 * Activate by setting spring.jpa.database-platform=postgresql in application.properties
 */
@Configuration
@EnableTransactionManagement
@ConditionalOnProperty(name = "spring.datasource.url", havingValue = "jdbc:postgresql://")
public class PostgreSQLDatabaseConfig {
/**	 * This configuration is only needed if you want to manually configure the DataSource and EntityManagerFactory.
	 * Spring Boot auto-configuration will handle this for you based on application.properties settings.
	 *
	 * If you want to use this manual configuration, make sure to set the following properties in application.properties:
	 *
	 * spring.datasource.url=jdbc:postgresql://localhost:5432/hibernatedb
	 * spring.datasource.username=postgres
	 * spring.datasource.password=password
	 * spring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect
	 *
	 * Otherwise, you can simply rely on Spring Boot's auto-configuration and remove this class.
	 */
   /** @Bean
    public DataSource postgresDataSource() {
        DriverManagerDataSource dataSource = new DriverManagerDataSource();
        dataSource.setDriverClassName("org.postgresql.Driver");
        dataSource.setUrl("jdbc:postgresql://localhost:5432/hibernatedb");
        dataSource.setUsername("postgres");
        dataSource.setPassword("password");
        return dataSource;
    }

    @Bean
    public LocalContainerEntityManagerFactoryBean entityManagerFactory(DataSource postgresDataSource) {
        LocalContainerEntityManagerFactoryBean em = new LocalContainerEntityManagerFactoryBean();
        em.setDataSource(postgresDataSource);
        em.setPackagesToScan("com.epam.hibernate.entity");
        em.setJpaVendorAdapter(new HibernateJpaVendorAdapter());
        em.setJpaProperties(postgresProperties());
        return em;
    }

    private Properties postgresProperties() {
        Properties properties = new Properties();
        properties.setProperty("hibernate.dialect", "org.hibernate.dialect.PostgreSQLDialect");
        properties.setProperty("hibernate.hbm2ddl.auto", "update");
        properties.setProperty("hibernate.show_sql", "true");
        properties.setProperty("hibernate.format_sql", "true");
        return properties;
    }*/
}
