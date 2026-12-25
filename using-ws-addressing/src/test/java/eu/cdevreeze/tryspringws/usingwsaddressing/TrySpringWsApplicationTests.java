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

package eu.cdevreeze.tryspringws.usingwsaddressing;

import eu.cdevreeze.tryspringws.usingwsaddressing.countryinfoservice.data.Country;
import eu.cdevreeze.tryspringws.usingwsaddressing.countryinfoservice.datasourcewiring.HibernateConfig;
import eu.cdevreeze.tryspringws.usingwsaddressing.countryinfoservice.datasourcewiring.HibernateTestConfig;
import eu.cdevreeze.tryspringws.usingwsaddressing.countryinfoservice.entity.ContinentEntity;
import eu.cdevreeze.tryspringws.usingwsaddressing.countryinfoservice.entity.CountryEntity;
import eu.cdevreeze.tryspringws.usingwsaddressing.countryinfoservice.service.impl.CountryServiceImpl;
import eu.cdevreeze.yaidom4j.dom.Document;
import eu.cdevreeze.yaidom4j.dom.ElementBuilder;
import eu.cdevreeze.yaidom4j.dom.GreenNodes;
import eu.cdevreeze.yaidom4j.dom.NodeBuilder;
import eu.cdevreeze.yaidom4j.io.DocumentParser;
import eu.cdevreeze.yaidom4j.io.DocumentParsers;
import eu.cdevreeze.yaidom4j.io.DocumentPrinters;
import jakarta.persistence.EntityManagerFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.ApplicationContext;
import org.springframework.http.MediaType;
import org.springframework.http.converter.xml.JacksonXmlHttpMessageConverter;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.springframework.util.Assert;
import org.xml.sax.InputSource;

import javax.xml.namespace.QName;
import java.io.StringReader;
import java.net.URI;
import java.sql.Connection;

import static eu.cdevreeze.yaidom4j.dom.NodeBuilder.elem;
import static eu.cdevreeze.yaidom4j.dom.NodeBuilder.text;
import static eu.cdevreeze.yaidom4j.queryapi.ElementPredicates.hasLocalName;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for Spring Boot application trying out SOAP web services through Spring-WS.
 * <p>
 * This test uses a random server port, and an embedded H2 test database.
 * <p>
 * See the book "Testing Spring Boot Applications Demystified" by Philip Riecks.
 *
 * @author Chris de Vreeze
 */
@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT
)
class TrySpringWsApplicationTests {

    private static final String SOAPENV_NS = "http://schemas.xmlsoap.org/soap/envelope/";
    private static final String WSA_NS = "http://www.w3.org/2005/08/addressing";
    private static final String TNS = "https://soap-service-free.mock.beeceptor.com/CountryInfoService4";

    @Autowired
    private ApplicationContext applicationContext;

    @LocalServerPort
    private int port;

    private RestTestClient restTestClient;

    @BeforeEach
    void setUp() {
        JacksonXmlHttpMessageConverter xmlMessageConverter = new JacksonXmlHttpMessageConverter();

        restTestClient = RestTestClient.bindToServer()
                .configureMessageConverters(clientBuilder -> clientBuilder.withXmlConverter(xmlMessageConverter))
                .build();

        EntityManagerFactory entityManagerFactory = applicationContext.getBean(EntityManagerFactory.class);

        entityManagerFactory.runInTransaction(entityManager -> {
            entityManager.persist(CountryEntity.from(null, "Netherlands", "NL", "NLD", 528));
            entityManager.persist(CountryEntity.from(null, "Russian Federation", "RU", "RUS", 643));
            entityManager.persist(CountryEntity.from(null, "Switzerland", "CH", "CHE", 756));
            entityManager.persist(ContinentEntity.from(null, "Asia", "AS"));
            entityManager.persist(ContinentEntity.from(null, "Europe", "EU"));
            entityManager.persist(ContinentEntity.from(null, "Antarctica", "AN"));
            entityManager.flush();
        });
    }

    @AfterEach
    void tearDown() {
        EntityManagerFactory entityManagerFactory = applicationContext.getBean(EntityManagerFactory.class);

        entityManagerFactory.runInTransaction(entityManager ->
                entityManager.runWithConnection((Connection connection) -> {
                    connection.setAutoCommit(false);
                    connection.createStatement().execute("DELETE FROM Country");
                    connection.createStatement().execute("DELETE FROM Continent");
                })
        );
    }

    @Test
    void contextLoads() {
        assertThat(applicationContext)
                .isNotNull()
                .satisfies(appContext -> {
                    // Embedded H2 test database, not the PostgreSQL database
                    assertThat(appContext.getBeansOfType(HibernateTestConfig.class)).hasSize(1);
                    assertThat(appContext.getBeansOfType(HibernateConfig.class)).isEmpty();
                    assertThat(appContext.getBeansOfType(CountryServiceImpl.class)).hasSize(1);
                });
    }

    @Test
    @DisplayName("should return all countries on valid request for countries")
    void shouldReturnCountries() {
        // When & Then
        GreenNodes.Element requestPayloadElem = elem(new QName(TNS, "ListOfCountryNamesByName", "tns")).build();
        GreenNodes.Element requestEnvelopeElem = wrapInRequestEnvelope(
                requestPayloadElem,
                "http://country-service/",
                "http://country-service/getCountries"
        );
        Document requestEnvelope = new Document(GreenNodes.Document.of(requestEnvelopeElem));
        String requestEnvelopeString = DocumentPrinters.instance().print(requestEnvelope);

        GreenNodes.Element expectedResponseElem =
                elem(new QName(TNS, "ListOfCountryNamesByNameResponse", "tns"))
                        .plusChild(
                                elem(new QName("ListOfCountryNamesByNameResult"))
                                        .plusChild(new Country("NL", "NLD", 528, "Netherlands").toXml())
                                        .plusChild(new Country("RU", "RUS", 643, "Russian Federation").toXml())
                                        .plusChild(new Country("CH", "CHE", 756, "Switzerland").toXml())
                        ).build();

        URI uri = URI.create(String.format("http://localhost:%d/services/CountryInfoService4", port));
        RestTestClient.ResponseSpec responseSpec = restTestClient.post()
                .uri(uri)
                .contentType(MediaType.TEXT_XML)
                .body(requestEnvelopeString)
                .exchange();

        // See https://www.baeldung.com/spring-resttestclient-guide
        responseSpec.expectStatus().isOk();
        responseSpec.expectHeader().contentTypeCompatibleWith(MediaType.TEXT_XML);
        responseSpec.expectBody(String.class)
                .consumeWith(response -> {
                    Assert.notNull(response.getResponseBody(), "Expected response body");
                    DocumentParser docParser = DocumentParsers.instance();
                    GreenNodes.Element responseEnvelopeElem =
                            docParser.parse(new InputSource(new StringReader(response.getResponseBody())))
                                    .documentElement()
                                    .greenTreeNode();
                    GreenNodes.Element responseElem = responseEnvelopeElem
                            .childElementStream(hasLocalName("Body"))
                            .flatMap(GreenNodes.Element::childElementStream)
                            .findFirst()
                            .orElseThrow();

                    assertThat(trimTextNodes(responseElem).toGreenClarkNode().removeInterElementWhitespace())
                            .isEqualTo(trimTextNodes(expectedResponseElem).toGreenClarkNode().removeInterElementWhitespace());
                });
    }

    private GreenNodes.Element wrapInRequestEnvelope(
            GreenNodes.Element requestPayloadElem,
            String wsaTo,
            String wsaAction
    ) {
        return elem(new QName(SOAPENV_NS, "Envelope", "soapenv"))
                .plusChild(
                        elem(new QName(SOAPENV_NS, "Header", "soapenv"))
                                .plusChild(
                                        elem(new QName(WSA_NS, "To", "wsa")).plusChild(text(wsaTo))
                                )
                                .plusChild(
                                        elem(new QName(WSA_NS, "Action", "wsa")).plusChild(text(wsaAction))
                                )
                )
                .plusChild(
                        elem(new QName(SOAPENV_NS, "Body", "soapenv")).plusChild(ElementBuilder.of(requestPayloadElem))
                )
                .build();
    }

    // Apparently needed to trim the sISOCode text node values!
    private GreenNodes.Element trimTextNodes(GreenNodes.Element element) {
        // Recursive
        return ElementBuilder.of(element).withChildren(
                element.children().stream()
                        .map(ch -> switch (ch) {
                            case GreenNodes.Element che -> trimTextNodes(che);
                            case GreenNodes.Text cht -> new GreenNodes.Text(cht.value().strip());
                            default -> ch;
                        })
                        .map(NodeBuilder::of)
                        .map(NodeBuilder::asCanBeChildBuilder)
                        .toList()
        ).build();
    }
}
