package com.epam.hibernate.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * Database Configuration (Optional)
 *
 * NOTE: This configuration class is OPTIONAL for this project.
 * Spring Boot auto-configuration already handles everything via application.properties.
 *
 * This class is provided to demonstrate how manual configuration works,
 * but all functionality is already working without it.
 *
 * What Spring Boot Auto-Configuration Already Provides:
 * - DataSource bean (from spring.datasource.* properties)
 * - EntityManagerFactory bean (from spring.jpa.* properties)
 * - PlatformTransactionManager bean
 * - JPA repository scanning
 *
 * You would only need manual configuration if you want to:
 * - Configure multiple datasources
 * - Customize EntityManagerFactory beyond properties
 * - Add custom interceptors or listeners
 * - Override default Spring Boot behavior
 */
@Configuration
@EnableTransactionManagement
public class DatabaseConfig {

    // No beans needed - Spring Boot auto-configuration handles everything!

    /*
     * Example: If you wanted to manually configure DataSource (NOT NEEDED):
     *
     * @Bean
     * public DataSource dataSource() {
     *     HikariDataSource dataSource = new HikariDataSource();
     *     dataSource.setJdbcUrl("jdbc:h2:mem:testdb");
     *     dataSource.setUsername("sa");
     *     dataSource.setPassword("");
     *     return dataSource;
     * }
     */

    /*
     * Example: If you wanted to manually configure EntityManagerFactory (NOT NEEDED):
     *
     * @Bean
     * public LocalContainerEntityManagerFactoryBean entityManagerFactory(
     *         DataSource dataSource) {
     *     LocalContainerEntityManagerFactoryBean em =
     *         new LocalContainerEntityManagerFactoryBean();
     *     em.setDataSource(dataSource);
     *     em.setPackagesToScan("com.epam.hibernate.entity");
     *
     *     HibernateJpaVendorAdapter vendorAdapter = new HibernateJpaVendorAdapter();
     *     em.setJpaVendorAdapter(vendorAdapter);
     *
     *     return em;
     * }
     */

    /*
     * Example: If you wanted to manually configure TransactionManager (NOT NEEDED):
     *
     * @Bean
     * public PlatformTransactionManager transactionManager(
     *         EntityManagerFactory entityManagerFactory) {
     *     JpaTransactionManager transactionManager = new JpaTransactionManager();
     *     transactionManager.setEntityManagerFactory(entityManagerFactory);
     *     return transactionManager;
     * }
     */

    /*
     * Example: Custom JPA properties (can also be set in application.properties)
     *
     * @Bean
     * public Properties jpaProperties() {
     *     Properties properties = new Properties();
     *     properties.setProperty("hibernate.hbm2ddl.auto", "create-drop");
     *     properties.setProperty("hibernate.show_sql", "true");
     *     properties.setProperty("hibernate.format_sql", "true");
     *     properties.setProperty("hibernate.dialect", "org.hibernate.dialect.H2Dialect");
     *     return properties;
     * }
     */
	
	/**How to create other database configuration classes:
		1. Create a new class in the com.epam.hibernate.config package (e.g., My
						  SQLDatabaseConfig.java).
			2. Annotate the class with @Configuration and @EnableTransactionManagement.
			3. Define beans for DataSource, EntityManagerFactory, and TransactionManager
			   if you want to override the default Spring Boot auto-configuration.
			   4. Set the appropriate properties for your database (e.g., MySQL, Postgre
					   			   SQL) in the bean definitions or in application.properties.
   			5. Ensure that your application.properties file has the correct spring.datasource
   						   and spring.jpa properties for the new database configuration.
    create class here for Postgresql
         						  					   			   
			   
		**/
}
