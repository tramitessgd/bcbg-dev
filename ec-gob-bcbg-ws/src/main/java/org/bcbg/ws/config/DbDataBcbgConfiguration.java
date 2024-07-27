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
        entityManagerFactoryRef = "mssqlDbDataBcbgEntityManager",
        transactionManagerRef = "mssqlDbDataBcbTransactionManager",
        basePackages = "org.bcbg.ws.repository.databcbg"
)
public class DbDataBcbgConfiguration {

    @Autowired
    private Environment env;

    @Bean(name = "mssqlDbDataBcbgEntityManager")
    public LocalContainerEntityManagerFactoryBean mssqlDbDataBcbgEntityManager() {
        final LocalContainerEntityManagerFactoryBean em = new LocalContainerEntityManagerFactoryBean();
        em.setDataSource(mssqlDbDataBcbDataSource());
        em.setPackagesToScan("org.bcbg.ws.entities.databcbg");
        em.setPersistenceUnitName("sqlServerDataBCBG");
        final HibernateJpaVendorAdapter vendorAdapter = new HibernateJpaVendorAdapter();
        em.setJpaVendorAdapter(vendorAdapter);
        final HashMap<String, Object> properties = new HashMap<>();
        properties.put("hibernate.dialect", env.getProperty("app.msdbdatabcbg.dialect"));
        em.setJpaPropertyMap(properties);
        return em;
    }

    @Bean
    @ConfigurationProperties(prefix = "app.msdbdatabcbg")
    public DataSource mssqlDbDataBcbDataSource() {
        return DataSourceBuilder
                .create()
                .build();
    }

    @Bean(name = "mssqlDbDataBcbTransactionManager")
    public PlatformTransactionManager mssqlDbDataBcbTransactionManager() {
        final JpaTransactionManager transactionManager = new JpaTransactionManager();
        transactionManager.setEntityManagerFactory(mssqlDbDataBcbgEntityManager().getObject());
        return transactionManager;
    }
}
