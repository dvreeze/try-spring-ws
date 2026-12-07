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

import module java.base;
import eu.cdevreeze.tryspringws.countryinfoservice.data.Continent;
import eu.cdevreeze.tryspringws.countryinfoservice.data.Country;
import eu.cdevreeze.tryspringws.countryinfoservice.entity.ContinentEntity;
import eu.cdevreeze.tryspringws.countryinfoservice.entity.CountryEntity;
import eu.cdevreeze.tryspringws.countryinfoservice.service.CountryService;
import jakarta.persistence.EntityAgent;
import jakarta.persistence.PersistenceAgent;
import jakarta.transaction.Transactional;
import org.hibernate.StatelessSession;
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

    // This is a proxy, and the "real" EntityAgent/StatelessSession is different all the time.
    @PersistenceAgent
    private @Nullable EntityAgent entityAgent;

    @Transactional(rollbackOn = Exception.class)
    @Override
    public List<Country> getCountries() {
        logStatelessSession(Objects.requireNonNull(entityAgent)); // Mind the particular StatelessSession instance

        String jpql = "select c from Country c";
        return entityAgent.createQuery(jpql, CountryEntity.class)
                .getResultList()
                .stream()
                .map(v -> new Country(v.getAlpha2Code(), v.getName()))
                .sorted(Comparator.comparing(Country::name))
                .collect(Collectors.collectingAndThen(Collectors.toList(), List::copyOf));
    }

    @Transactional(rollbackOn = Exception.class)
    @Override
    public List<Continent> getContinents() {
        logStatelessSession(Objects.requireNonNull(entityAgent)); // Mind the particular StatelessSession instance

        String jpql = "select c from Continent c";
        return entityAgent.createQuery(jpql, ContinentEntity.class)
                .getResultList()
                .stream()
                .map(v -> new Continent(v.getCode(), v.getName()))
                .sorted(Comparator.comparing(Continent::name))
                .collect(Collectors.collectingAndThen(Collectors.toList(), List::copyOf));
    }

    private void logStatelessSession(EntityAgent entityAgent) {
        logger.debug("StatelessSession: {}", entityAgent.unwrap(StatelessSession.class));
    }
}
