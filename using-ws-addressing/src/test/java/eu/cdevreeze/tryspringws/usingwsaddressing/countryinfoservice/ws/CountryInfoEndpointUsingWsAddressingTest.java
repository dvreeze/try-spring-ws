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

package eu.cdevreeze.tryspringws.usingwsaddressing.countryinfoservice.ws;

import eu.cdevreeze.tryspringws.usingwsaddressing.countryinfoservice.data.Country;
import eu.cdevreeze.tryspringws.usingwsaddressing.countryinfoservice.service.CountryService;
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
import static eu.cdevreeze.yaidom4j.dom.GreenNodes.text;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;
import static org.springframework.ws.test.server.RequestCreators.withSoapEnvelope;
import static org.springframework.ws.test.server.ResponseMatchers.*;

/**
 * "Sliced" test for endpoint {@link CountryInfoEndpointUsingWsAddressing}.
 * <p>
 * See for example <a href="https://www.baeldung.com/spring-webserviceservertest">Spring WS Server Test</a>.
 * <p>
 * Also see the book "Testing Spring Boot Applications Demystified" by Philip Riecks.
 *
 * @author Chris de Vreeze
 */
@WebServiceServerTest(CountryInfoEndpointUsingWsAddressing.class)
@Import(MyWsConfigurer.class)
class CountryInfoEndpointUsingWsAddressingTest {

    private static final String SOAPENV_NS = "http://schemas.xmlsoap.org/soap/envelope/";
    private static final String WSA_NS = "http://www.w3.org/2005/08/addressing";
    private static final String TNS = "https://soap-service-free.mock.beeceptor.com/CountryInfoService4";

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
        GreenNodes.Element requestPayloadElem = elem(new QName(TNS, "ListOfCountryNamesByName", "tns"));
        GreenNodes.Element requestEnvelopeElem = wrapInRequestEnvelope(
                requestPayloadElem,
                "http://country-service/",
                "http://country-service/getCountries"
        );
        Document requestEnvelope = new Document(GreenNodes.Document.of(requestEnvelopeElem));

        GreenNodes.Element expectedResponseElem =
                elem(new QName(TNS, "ListOfCountryNamesByNameResponse", "tns"))
                        .plusChild(
                                elem(new QName("ListOfCountryNamesByNameResult"))
                                        .plusChild(new Country("NL", "NLD", 528, "Netherlands").toXml())
                                        .plusChild(new Country("RU", "RUS", 643, "Russian Federation").toXml())
                                        .plusChild(new Country("CH", "CHE", 756, "Switzerland").toXml())
                        ).withParentScopeIgnoringDefaultNS(NamespaceScope.empty());
        Document expectedResponse = new Document(GreenNodes.Document.of(expectedResponseElem));

        mockWebServiceClient.sendRequest(withSoapEnvelope(new ImmutableDomSource(requestEnvelope)))
                .andExpect(noFault())
                .andExpect(payload(new ImmutableDomSource(expectedResponse)))
                .andExpect(validPayload(new ClassPathResource("/META-INF/wsdl/CountryInfoService4.xsd")));
    }

    @Test
    @DisplayName("cannot find an endpoint on an invalid wsa:To value")
    void shouldNotFindEndpointOnWrongWsaTo() {
        // When & Then
        GreenNodes.Element requestPayloadElem = elem(new QName(TNS, "ListOfCountryNamesByName", "tns"));
        String invalidWsaTo = "http://invalid-wsa-to/";
        GreenNodes.Element requestEnvelopeElem = wrapInRequestEnvelope(
                requestPayloadElem,
                invalidWsaTo,
                "http://country-service/getCountries"
        );
        Document requestEnvelope = new Document(GreenNodes.Document.of(requestEnvelopeElem));

        assertThrows(
                AssertionError.class,
                () -> mockWebServiceClient.sendRequest(withSoapEnvelope(new ImmutableDomSource(requestEnvelope)))
        );
    }

    @Test
    @DisplayName("cannot find an endpoint on an invalid wsa:Action value")
    void shouldNotFindEndpointOnWrongWsaAction() {
        // When & Then
        GreenNodes.Element requestPayloadElem = elem(new QName(TNS, "ListOfCountryNamesByName", "tns"));
        String invalidWsaAction = "http://country-service/invalid-wsa-action";
        GreenNodes.Element requestEnvelopeElem = wrapInRequestEnvelope(
                requestPayloadElem,
                "http://country-service/",
                invalidWsaAction
        );
        Document requestEnvelope = new Document(GreenNodes.Document.of(requestEnvelopeElem));

        assertThrows(
                AssertionError.class,
                () -> mockWebServiceClient.sendRequest(withSoapEnvelope(new ImmutableDomSource(requestEnvelope)))
        );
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
                        elem(new QName(SOAPENV_NS, "Body", "soapenv")).plusChild(requestPayloadElem)
                )
                .withParentScopeIgnoringDefaultNS(NamespaceScope.empty());
    }
}
