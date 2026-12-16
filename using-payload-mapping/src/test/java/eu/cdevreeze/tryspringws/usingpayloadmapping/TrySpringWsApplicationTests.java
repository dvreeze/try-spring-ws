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

package eu.cdevreeze.tryspringws.usingpayloadmapping;

import eu.cdevreeze.tryspringws.usingpayloadmapping.countryinfoservice.datasourcewiring.HibernateConfig;
import eu.cdevreeze.tryspringws.usingpayloadmapping.countryinfoservice.datasourcewiring.HibernateTestConfig;
import eu.cdevreeze.tryspringws.usingpayloadmapping.countryinfoservice.service.impl.CountryServiceImpl;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for Spring Boot application trying out SOAP web services through Spring-WS.
 *
 * @author Chris de Vreeze
 */
@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT
)
class TrySpringWsApplicationTests {

    @Autowired
    private ApplicationContext applicationContext;

    @Test
    void contextLoads() {
        assertThat(applicationContext)
                .isNotNull()
                .satisfies(appContext -> {
                    assertThat(appContext.getBeansOfType(HibernateTestConfig.class)).hasSize(1);
                    assertThat(appContext.getBeansOfType(HibernateConfig.class)).isEmpty();
                    assertThat(appContext.getBeansOfType(CountryServiceImpl.class)).hasSize(1);
                });
    }

}
