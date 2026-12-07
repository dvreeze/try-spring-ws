/*
 * Copyright 2026-2026 Chris de Vreeze
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package eu.cdevreeze.tryspringws.countryinfoservice.service.impl;

import jakarta.persistence.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.transaction.PlatformTransactionManager;

/**
 * Hibernate configuration. Also see <a href="https://www.baeldung.com/hibernate-spring">Hibernate Spring</a>,
 * but keep in mind that Spring Boot can autoconfigure many of the beans mentioned there.
 *
 * @author Chris de Vreeze
 */
@Configuration
public class HibernateConfig {

    // Something is off in the wiring. It seems each query is executed twice, once with an EntityManager, once with an EntityAgent.

    @Bean
    public LocalContainerEntityManagerFactoryBean entityManagerFactory() {
        LocalContainerEntityManagerFactoryBean emf = new LocalContainerEntityManagerFactoryBean();
        emf.setPersistenceConfiguration(persistenceConfiguration());
        emf.setPackagesToScan("eu.cdevreeze.tryspringws.countryinfoservice.entity");
        return emf;
    }

    @Bean
    public PlatformTransactionManager hibernateTransactionManager() {
        JpaTransactionManager transactionManager = new JpaTransactionManager();
        transactionManager.setEntityManagerFactory(entityManagerFactory().getObject());
        return transactionManager;
    }

    @Bean
    public PersistenceConfiguration persistenceConfiguration() {
        PersistenceConfiguration persistenceConfig = new PersistenceConfiguration("countries")
                .transactionType(PersistenceUnitTransactionType.RESOURCE_LOCAL)
                .defaultToOneFetchType(FetchType.LAZY)
                .provider("org.hibernate.jpa.HibernatePersistenceProvider")
                .property(PersistenceConfiguration.JDBC_DRIVER, "org.postgresql.Driver") // no connection pooling
                .property(Persistence.ConnectionProperties.JDBC_URL, "jdbc:postgresql://localhost:5432/countries")
                .property(Persistence.ConnectionProperties.JDBC_USER, "postgres")
                .property(Persistence.ConnectionProperties.JDBC_PASSWORD, "postgres") // don't do this in production!
                .property("hibernate.connection.provider_class", "AgroalConnectionProvider")
                .schemaManagementDatabaseAction(SchemaManagementAction.VALIDATE);
        if (persistenceConfig.defaultToOneFetchType() != FetchType.LAZY) {
            throw new IllegalStateException("By all means, the default to-one fetch type must be set to LAZY");
        }
        return persistenceConfig;
    }
}
