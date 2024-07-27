package org.bcbg.ws.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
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
        entityManagerFactoryRef = "mssqlDbSecurityEntityManager",
        transactionManagerRef = "mssqlDbSecurityTransactionManager",
        basePackages = "org.bcbg.ws.repository.security"
)
public class DbSeguridadConfiguration {

    @Autowired
    private Environment env;

    @Bean(name = "mssqlDbSecurityEntityManager")
    public LocalContainerEntityManagerFactoryBean mssqlDbSecurityEntityManager() {
        final LocalContainerEntityManagerFactoryBean em = new LocalContainerEntityManagerFactoryBean();
        em.setDataSource(mssqlDbSecurityDataSource());
        em.setPackagesToScan("org.bcbg.ws.entities.security");
        em.setPersistenceUnitName("sqlServerSecurity");
        final HibernateJpaVendorAdapter vendorAdapter = new HibernateJpaVendorAdapter();
        em.setJpaVendorAdapter(vendorAdapter);
        final HashMap<String, Object> properties = new HashMap<>();
        properties.put("hibernate.dialect", env.getProperty("app.msdb.dialect"));
        em.setJpaPropertyMap(properties);
        return em;
    }

    @Bean
    @ConfigurationProperties(prefix = "app.msdb")
    public DataSource mssqlDbSecurityDataSource() {
        return DataSourceBuilder
                .create()
                .build();
    }

    @Bean(name = "mssqlDbSecurityTransactionManager")
    public PlatformTransactionManager mssqlDbSecurityTransactionManager() {
        final JpaTransactionManager transactionManager = new JpaTransactionManager();
        transactionManager.setEntityManagerFactory(mssqlDbSecurityEntityManager().getObject());
        return transactionManager;
    }
}
