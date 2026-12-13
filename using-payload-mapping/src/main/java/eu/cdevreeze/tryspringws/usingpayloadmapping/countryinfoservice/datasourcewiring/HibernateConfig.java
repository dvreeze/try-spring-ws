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

package eu.cdevreeze.tryspringws.usingpayloadmapping.countryinfoservice.datasourcewiring;

import eu.cdevreeze.tryspringws.usingpayloadmapping.countryinfoservice.entity.ContinentEntity;
import eu.cdevreeze.tryspringws.usingpayloadmapping.countryinfoservice.entity.CountryEntity;
import jakarta.persistence.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingClass;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.transaction.PlatformTransactionManager;

/**
 * Hibernate configuration. Also see <a href="https://www.baeldung.com/hibernate-spring">Hibernate Spring</a>,
 * but keep in mind that Spring Boot can easily autoconfigure these beans as well.
 *
 * @author Chris de Vreeze
 */
@Configuration
@ConditionalOnMissingClass("org.junit.jupiter.api.Test")
@PropertySource("classpath:/datasource.properties")
public class HibernateConfig {

    private final String driverClassName;
    private final String jdbcUrl;
    private final String userName;
    private final String password;

    public HibernateConfig(
            @Value("${datasource.hikari.driver-class-name}") String driverClassName,
            @Value("${datasource.hikari.jdbc-url}") String jdbcUrl,
            @Value("${datasource.hikari.username}") String userName,
            @Value("${datasource.hikari.password}") String password
    ) {
        this.driverClassName = driverClassName;
        this.jdbcUrl = jdbcUrl;
        this.userName = userName;
        this.password = password;
    }

    @Bean
    public PlatformTransactionManager transactionManager() {
        JpaTransactionManager transactionManager = new JpaTransactionManager();
        transactionManager.setEntityManagerFactory(entityManagerFactory());
        return transactionManager;
    }

    @Bean
    public EntityManagerFactory entityManagerFactory() {
        PersistenceConfiguration persistenceConfig = new PersistenceConfiguration("countries")
                .transactionType(PersistenceUnitTransactionType.RESOURCE_LOCAL)
                .defaultToOneFetchType(FetchType.LAZY)
                .provider("org.hibernate.jpa.HibernatePersistenceProvider")
                .property(PersistenceConfiguration.JDBC_DRIVER, driverClassName)
                .property(Persistence.ConnectionProperties.JDBC_URL, jdbcUrl)
                .property(Persistence.ConnectionProperties.JDBC_USER, userName)
                .property(Persistence.ConnectionProperties.JDBC_PASSWORD, password)
                .schemaManagementDatabaseAction(SchemaManagementAction.VALIDATE)
                .managedClass(CountryEntity.class)
                .managedClass(ContinentEntity.class);
        if (persistenceConfig.defaultToOneFetchType() != FetchType.LAZY) {
            throw new IllegalStateException("By all means, the default to-one fetch type must be set to LAZY");
        }
        return persistenceConfig.createEntityManagerFactory();
    }
}
