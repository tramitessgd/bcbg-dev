package org.bcbg.ws.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;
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
        entityManagerFactoryRef = "mssqlDbRRHHEntityManager",
        transactionManagerRef = "mssqlDbRRHHTransactionManager",
        basePackages = "org.bcbg.ws.repository.rrhh"
)
public class DbRRHHConfiguration {

    @Autowired
    private Environment env;

    @Bean(name = "mssqlDbRRHHEntityManager")
    public LocalContainerEntityManagerFactoryBean mssqlDbRRHHEntityManager() {
        final LocalContainerEntityManagerFactoryBean em = new LocalContainerEntityManagerFactoryBean();
        em.setDataSource(mssqlDbRRHHDataSource());
        em.setPackagesToScan("org.bcbg.ws.entities.rrhh");
        em.setPersistenceUnitName("sqlServerRecursosHumanos");
        final HibernateJpaVendorAdapter vendorAdapter = new HibernateJpaVendorAdapter();
        em.setJpaVendorAdapter(vendorAdapter);
        final HashMap<String, Object> properties = new HashMap<>();
        properties.put("hibernate.dialect", env.getProperty("app.msdbrrhh.dialect"));
        em.setJpaPropertyMap(properties);
        return em;
    }

    @Bean
    @ConfigurationProperties(prefix = "app.msdbrrhh")
    public DataSource mssqlDbRRHHDataSource() {
        return DataSourceBuilder
                .create()
                .build();
    }

    @Bean(name = "mssqlDbRRHHTransactionManager")
    public PlatformTransactionManager mssqlDbRRHHTransactionManager() {
        final JpaTransactionManager transactionManager = new JpaTransactionManager();
        transactionManager.setEntityManagerFactory(mssqlDbRRHHEntityManager().getObject());
        return transactionManager;
    }
}
