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

package eu.cdevreeze.tryspringws.usingpayloadmapping.countryinfoservice.service.impl;

import module java.base;
import eu.cdevreeze.tryspringws.usingpayloadmapping.countryinfoservice.data.Continent;
import eu.cdevreeze.tryspringws.usingpayloadmapping.countryinfoservice.data.Country;
import eu.cdevreeze.tryspringws.usingpayloadmapping.countryinfoservice.entity.ContinentEntity;
import eu.cdevreeze.tryspringws.usingpayloadmapping.countryinfoservice.entity.CountryEntity;
import eu.cdevreeze.tryspringws.usingpayloadmapping.countryinfoservice.service.CountryService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import org.hibernate.Session;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Country info service implementation.
 *
 * @author Chris de Vreeze
 */
@Service
public class CountryServiceImpl implements CountryService {

    private static final Logger logger = LoggerFactory.getLogger(CountryServiceImpl.class);

    // If I try to use an EntityAgent instead, it seems that each query is executed twice, once with EntityAgent, once with EntityManager

    @PersistenceContext
    private @Nullable EntityManager entityManager;

    @Transactional(rollbackOn = Exception.class)
    @Override
    public List<Country> getCountries() {
        logSession(Objects.requireNonNull(entityManager)); // Mind the particular Session instance

        String jpql = "select c from Country c";
        return entityManager.createQuery(jpql, CountryEntity.class)
                .getResultList()
                .stream()
                .map(v ->
                        new Country(
                                v.getAlpha2Code(),
                                v.getAlpha3Code(),
                                v.getNumericCode(),
                                v.getName()
                        )
                )
                .sorted(Comparator.comparing(Country::name))
                .collect(Collectors.collectingAndThen(Collectors.toList(), List::copyOf));
    }

    @Transactional(rollbackOn = Exception.class)
    @Override
    public List<Continent> getContinents() {
        logSession(Objects.requireNonNull(entityManager)); // Mind the particular Session instance

        String jpql = "select c from Continent c";
        return entityManager.createQuery(jpql, ContinentEntity.class)
                .getResultList()
                .stream()
                .map(v -> new Continent(v.getCode(), v.getName()))
                .sorted(Comparator.comparing(Continent::name))
                .collect(Collectors.collectingAndThen(Collectors.toList(), List::copyOf));
    }

    private void logSession(EntityManager entityManager) {
        logger.debug("Session: {}", entityManager.unwrap(Session.class));
    }
}
