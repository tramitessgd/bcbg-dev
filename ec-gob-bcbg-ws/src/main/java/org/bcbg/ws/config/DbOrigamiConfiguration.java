package org.bcbg.ws.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.boot.orm.jpa.hibernate.SpringImplicitNamingStrategy;
import org.springframework.boot.orm.jpa.hibernate.SpringPhysicalNamingStrategy;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.core.env.Environment;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.sql.DataSource;
import java.util.HashMap;

@Configuration
@EnableTransactionManagement
@EnableJpaRepositories(
        entityManagerFactoryRef = "mssqlDbOrigamiEntityManager",
        transactionManagerRef = "mssqlDbOrigamiTransactionManager",
        basePackages = "org.bcbg.ws.repository.origami"
)
public class DbOrigamiConfiguration {

    private final Environment env;

    public DbOrigamiConfiguration(Environment env) {
        this.env = env;
    }

    @Bean(name = "mssqlDbOrigamiEntityManager")
    @Primary
    public LocalContainerEntityManagerFactoryBean mssqlDbOrigamiEntityManager() {
        final LocalContainerEntityManagerFactoryBean em = new LocalContainerEntityManagerFactoryBean();
        em.setDataSource(mssqlDbOrigamiDataSource());
        em.setPackagesToScan("org.bcbg.ws.entities.origami");
        em.setPersistenceUnitName("sqlServerOrigami");
        final HibernateJpaVendorAdapter vendorAdapter = new HibernateJpaVendorAdapter();
        em.setJpaVendorAdapter(vendorAdapter);
        final HashMap<String, Object> properties = new HashMap<>();
        properties.put("hibernate.dialect", env.getProperty("app.msdbtransaction.dialect"));
        properties.put("hibernate.implicit_naming_strategy", SpringImplicitNamingStrategy.class.getName());
        properties.put("hibernate.physical_naming_strategy", SpringPhysicalNamingStrategy.class.getName());
        //properties.put("hibernate.show_sql", "true");

        em.setJpaPropertyMap(properties);
        return em;
    }

    @Bean
    @Primary
    @ConfigurationProperties(prefix = "app.msdbtransaction")
    public DataSource mssqlDbOrigamiDataSource() {
        return DataSourceBuilder
                .create()
                .build();
    }

    @Bean(name = "mssqlDbOrigamiTransactionManager")
    @Primary
    public PlatformTransactionManager mssqlDbOrigamiTransactionManager() {
        final JpaTransactionManager transactionManager = new JpaTransactionManager();
        transactionManager.setEntityManagerFactory(mssqlDbOrigamiEntityManager().getObject());
        return transactionManager;
    }
}
