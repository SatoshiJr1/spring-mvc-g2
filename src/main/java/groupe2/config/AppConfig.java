package groupe2.config;

import org.apache.commons.dbcp2.BasicDataSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.persistence.EntityManagerFactory;
import javax.sql.DataSource;

@Configuration
@EnableTransactionManagement
public class AppConfig {

    /**
     * Lit une variable d'environnement avec une valeur par defaut.
     * Permet de garder la config locale (IntelliJ + Postgres local) tout en
     * fonctionnant dans Docker / docker-compose ou en CI sans modifier le code.
     */
    private static String env(String key, String defaultValue) {
        String value = System.getenv(key);

        if (value == null || value.trim().isEmpty()) {
            value = System.getProperty(key);
        }
        return (value == null || value.trim().isEmpty()) ? defaultValue : value.trim();
    }

    @Bean(destroyMethod = "close")
    public DataSource dataSource() {

        BasicDataSource ds = new BasicDataSource();
        ds.setDriverClassName(env("DB_DRIVER", "org.postgresql.Driver"));
        ds.setUrl(env("DB_URL", "jdbc:postgresql://localhost:5432/groupe2_mvc"));
        ds.setUsername(env("DB_USERNAME", "postgres"));
        ds.setPassword(env("DB_PASSWORD", "passer"));

        // pool de connexions : evite l'echec au demarrage si Postgres n'est pas encore pret (docker-compose)
        ds.setInitialSize(2);
        ds.setMaxTotal(10);
        ds.setTestOnBorrow(true);
        ds.setValidationQuery("SELECT 1");

        return ds;
    }

    @Bean
    public LocalContainerEntityManagerFactoryBean entityManagerFactory() {

        LocalContainerEntityManagerFactoryBean em =
                new LocalContainerEntityManagerFactoryBean();

        em.setDataSource(dataSource());
        em.setPackagesToScan("groupe2.entity");
        HibernateJpaVendorAdapter vendorAdapter =
                new HibernateJpaVendorAdapter();

        em.setJpaVendorAdapter(vendorAdapter);

        // options Hibernate (important pour PostgreSQL)
        java.util.Properties props = new java.util.Properties();
        props.put("hibernate.dialect", env("HIBERNATE_DIALECT", "org.hibernate.dialect.PostgreSQLDialect"));
        props.put("hibernate.hbm2ddl.auto", env("HIBERNATE_DDL_AUTO", "update"));
        props.put("hibernate.show_sql", env("HIBERNATE_SHOW_SQL", "true"));
        props.put("hibernate.format_sql", "true");
        em.setJpaProperties(props);

        return em;
    }

    @Bean
    public PlatformTransactionManager transactionManager( EntityManagerFactory emf) {
        JpaTransactionManager txManager = new JpaTransactionManager();
         txManager.setEntityManagerFactory(emf);
        return txManager;
    }
}
