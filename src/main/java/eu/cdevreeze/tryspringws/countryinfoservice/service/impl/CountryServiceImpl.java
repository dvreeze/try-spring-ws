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
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.PersistenceUnit;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

/**
 * Country info service implementation.
 *
 * @author Chris de Vreeze
 */
@Service
public class CountryServiceImpl implements CountryService {

    @PersistenceUnit
    private EntityManagerFactory entityManagerFactory;

    @Transactional(rollbackOn = Exception.class)
    @Override
    public List<Country> getCountries() {
        return entityManagerFactory.callInTransaction(EntityAgent.class, entityAgent -> {
            String jpql = "select c from Country c";
            return entityAgent.createQuery(jpql, CountryEntity.class)
                    .getResultList()
                    .stream()
                    .map(v -> new Country(v.getAlpha2Code(), v.getName()))
                    .sorted(Comparator.comparing(Country::name))
                    .collect(Collectors.collectingAndThen(Collectors.toList(), List::copyOf));
        });
    }

    @Transactional(rollbackOn = Exception.class)
    @Override
    public List<Continent> getContinents() {
        return entityManagerFactory.callInTransaction(EntityAgent.class, entityAgent -> {
            String jpql = "select c from Continent c";
            return entityAgent.createQuery(jpql, ContinentEntity.class)
                    .getResultList()
                    .stream()
                    .map(v -> new Continent(v.getCode(), v.getName()))
                    .sorted(Comparator.comparing(Continent::name))
                    .collect(Collectors.collectingAndThen(Collectors.toList(), List::copyOf));
        });
    }
}
