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

package eu.cdevreeze.tryspringws.usingpayloadmapping.countryinfoservice.service;

import eu.cdevreeze.tryspringws.usingpayloadmapping.countryinfoservice.data.Continent;
import eu.cdevreeze.tryspringws.usingpayloadmapping.countryinfoservice.data.Country;
import eu.cdevreeze.tryspringws.usingpayloadmapping.countryinfoservice.entity.ContinentEntity;
import eu.cdevreeze.tryspringws.usingpayloadmapping.countryinfoservice.entity.CountryEntity;
import eu.cdevreeze.tryspringws.usingpayloadmapping.countryinfoservice.service.impl.CountryServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * "Sliced" test for service {@link CountryService}.
 * <p>
 * See for example <a href="https://www.baeldung.com/junit-datajpatest-repository">JUnit DataJpaTest</a>.
 * <p>
 * Also see the book "Testing Spring Boot Applications Demystified" by Philip Riecks.
 *
 * @author Chris de Vreeze
 */
@DataJpaTest
@Import({CountryServiceImpl.class})
class CountryServiceTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private CountryService countryService;

    @BeforeEach
    void setUp() {
        entityManager.persist(CountryEntity.from(null, "Netherlands", "NL", "NLD", 528));
        entityManager.persist(CountryEntity.from(null, "Russian Federation", "RU", "RUS", 643));
        entityManager.persist(CountryEntity.from(null, "Switzerland", "CH", "CHE", 756));
        entityManager.persist(ContinentEntity.from(null, "Asia", "AS"));
        entityManager.persist(ContinentEntity.from(null, "Europe", "EU"));
        entityManager.persist(ContinentEntity.from(null, "Antarctica", "AN"));
        entityManager.flush();
    }

    @Test
    @DisplayName("should return all countries")
    void shouldReturnAllCountries() {
        List<Country> countries = countryService.getCountries();

        assertThat(countries)
                .isNotNull()
                .hasSize(3)
                .anySatisfy(c -> {
                    assertThat(c.name()).isEqualTo("Netherlands");
                    assertThat(c.alpha2Code()).isEqualTo("NL");
                    assertThat(c.alpha3Code()).isEqualTo("NLD");
                })
                .anySatisfy(c -> {
                    assertThat(c.name()).isEqualTo("Russian Federation");
                    assertThat(c.alpha2Code()).isEqualTo("RU");
                    assertThat(c.alpha3Code()).isEqualTo("RUS");
                })
                .anySatisfy(c -> {
                    assertThat(c.name()).isEqualTo("Switzerland");
                    assertThat(c.alpha2Code()).isEqualTo("CH");
                    assertThat(c.alpha3Code()).isEqualTo("CHE");
                });
    }

    @Test
    @DisplayName("should return all continents")
    void shouldReturnAllContinents() {
        List<Continent> continents = countryService.getContinents();

        assertThat(continents)
                .isNotNull()
                .hasSize(3)
                .anySatisfy(c -> {
                    assertThat(c.name()).isEqualTo("Asia");
                    assertThat(c.code()).isEqualTo("AS");
                })
                .anySatisfy(c -> {
                    assertThat(c.name()).isEqualTo("Europe");
                    assertThat(c.code()).isEqualTo("EU");
                })
                .anySatisfy(c -> {
                    assertThat(c.name()).isEqualTo("Antarctica");
                    assertThat(c.code()).isEqualTo("AN");
                });
    }
}
