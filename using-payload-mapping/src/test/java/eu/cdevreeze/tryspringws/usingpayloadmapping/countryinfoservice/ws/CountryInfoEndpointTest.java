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

package eu.cdevreeze.tryspringws.usingpayloadmapping.countryinfoservice.ws;

import eu.cdevreeze.tryspringws.usingpayloadmapping.countryinfoservice.data.Country;
import eu.cdevreeze.tryspringws.usingpayloadmapping.countryinfoservice.service.CountryService;
import eu.cdevreeze.yaidom4j.core.NamespaceScope;
import eu.cdevreeze.yaidom4j.dom.Document;
import eu.cdevreeze.yaidom4j.dom.GreenNodes;
import eu.cdevreeze.yaidom4j.io.ImmutableDomSource;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webservices.test.autoconfigure.server.WebServiceServerTest;
import org.springframework.context.annotation.Import;
import org.springframework.core.io.ClassPathResource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.ws.test.server.MockWebServiceClient;

import javax.xml.namespace.QName;
import java.io.IOException;
import java.util.List;

import static eu.cdevreeze.yaidom4j.dom.GreenNodes.elem;
import static org.mockito.Mockito.when;
import static org.springframework.ws.test.server.RequestCreators.withPayload;
import static org.springframework.ws.test.server.ResponseMatchers.*;

/**
 * "Sliced" test for endpoint {@link CountryInfoEndpoint}.
 * <p>
 * See for example <a href="https://www.baeldung.com/spring-webserviceservertest">Spring WS Server Test</a>.
 * <p>
 * Also see the book "Testing Spring Boot Applications Demystified" by Philip Riecks.
 *
 * @author Chris de Vreeze
 */
@WebServiceServerTest(CountryInfoEndpoint.class)
@Import(MyWsConfigurer.class)
class CountryInfoEndpointTest {

    private static final String TNS = "https://soap-service-free.mock.beeceptor.com/CountryInfoService";

    @Autowired
    private MockWebServiceClient mockWebServiceClient;

    @MockitoBean
    private CountryService countryService;

    @Test
    @DisplayName("should return all countries on valid request for countries")
    void shouldReturnCountries() throws IOException {
        // Given
        when(countryService.getCountries()).thenReturn(
                List.of(
                        new Country("NL", "NLD", 528, "Netherlands"),
                        new Country("RU", "RUS", 643, "Russian Federation"),
                        new Country("CH", "CHE", 756, "Switzerland")
                )
        );

        // When & Then
        GreenNodes.Element requestElem = elem(new QName(TNS, "ListOfCountryNamesByName", "tns"));
        Document request = new Document(GreenNodes.Document.of(requestElem));

        GreenNodes.Element expectedResponseElem =
                elem(new QName(TNS, "ListOfCountryNamesByNameResponse", "tns"))
                        .plusChild(
                                elem(new QName("ListOfCountryNamesByNameResult"))
                                        .plusChild(new Country("NL", "NLD", 528, "Netherlands").toXml())
                                        .plusChild(new Country("RU", "RUS", 643, "Russian Federation").toXml())
                                        .plusChild(new Country("CH", "CHE", 756, "Switzerland").toXml())
                        ).withParentScopeIgnoringDefaultNS(NamespaceScope.empty());
        Document expectedResponse = new Document(GreenNodes.Document.of(expectedResponseElem));

        mockWebServiceClient.sendRequest(withPayload(new ImmutableDomSource(request)))
                .andExpect(noFault())
                .andExpect(payload(new ImmutableDomSource(expectedResponse)))
                .andExpect(validPayload(new ClassPathResource("/META-INF/wsdl/CountryInfoService.xsd")));
    }
}
