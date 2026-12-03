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

package eu.cdevreeze.tryspringws.countryinfoservice;

import module java.base;
import module java.xml;
import eu.cdevreeze.yaidom4j.core.NamespaceScope;
import eu.cdevreeze.yaidom4j.dom.GreenNodes;
import eu.cdevreeze.yaidom4j.parse.JaxpDomToImmutableDomConverter;
import eu.cdevreeze.yaidom4j.print.ImmutableDomToJaxpDomConverter;
import org.springframework.util.Assert;
import org.springframework.ws.server.endpoint.annotation.Endpoint;
import org.springframework.ws.server.endpoint.annotation.PayloadRoot;
import org.springframework.ws.server.endpoint.annotation.RequestPayload;
import org.springframework.ws.server.endpoint.annotation.ResponsePayload;

import static eu.cdevreeze.tryspringws.countryinfoservice.Constants.NS;
import static eu.cdevreeze.yaidom4j.dom.GreenNodes.elem;

/**
 * Country info SOAP web service endpoint.
 *
 * @author Chris de Vreeze
 */
@Endpoint
public class CountryInfoEndpoint {

    private final CountryService countryService;

    public CountryInfoEndpoint(final CountryService countryService) {
        this.countryService = countryService;
    }

    @PayloadRoot(localPart = "ListOfCountryNamesByName", namespace = NS)
    @ResponsePayload
    public org.w3c.dom.Element getListOfCountries(@RequestPayload org.w3c.dom.Element request) throws ParserConfigurationException {
        GreenNodes.Element immutableDomRequest = toImmutableElement(request);

        QName expectedName = new QName(NS, "ListOfCountryNamesByName", "tns");
        Assert.state(immutableDomRequest.elementName().equals(expectedName), expectedName + " element name not found");

        List<Country> countries = countryService.getCountries();

        GreenNodes.Element response = elem(new QName(NS, "ListOfCountryNamesByNameResponse", "tns"))
                .plusChild(
                        elem(new QName("", "ListOfCountryNamesByNameResult"))
                                .plusChildren(
                                        countries.stream()
                                                .map(v -> v.toXml("").asCanBeChild())
                                                .toList()
                                ).withParentAttributeScope(NamespaceScope.of("tns", NS))
                );

        org.w3c.dom.Document w3cDoc = DocumentBuilderFactory.newDefaultNSInstance().newDocumentBuilder().newDocument();
        return toW3cDomElement(response, w3cDoc, response.namespaceScope());
    }

    @PayloadRoot(localPart = "ListOfContinentsByName", namespace = NS)
    @ResponsePayload
    public org.w3c.dom.Element getListOfContinents(@RequestPayload org.w3c.dom.Element request) throws ParserConfigurationException {
        GreenNodes.Element immutableDomRequest = toImmutableElement(request);

        QName expectedName = new QName(NS, "ListOfContinentsByName", "tns");
        Assert.state(immutableDomRequest.elementName().equals(expectedName), expectedName + " element name not found");

        List<Continent> continents = countryService.getContinents();

        GreenNodes.Element response = elem(new QName(NS, "ListOfContinentsByNameResponse", "tns"))
                .plusChild(
                        elem(new QName("", "ListOfContinentsByNameResult"))
                                .plusChildren(
                                        continents.stream()
                                                .map(v -> v.toXml("").asCanBeChild())
                                                .toList()
                                ).withParentAttributeScope(NamespaceScope.of("tns", NS))
                );

        org.w3c.dom.Document w3cDoc = DocumentBuilderFactory.newDefaultNSInstance().newDocumentBuilder().newDocument();
        return toW3cDomElement(response, w3cDoc, response.namespaceScope());
    }

    private GreenNodes.Element toImmutableElement(org.w3c.dom.Element w3cDomElement) {
        // A hack
        NamespaceScope nsScope = Optional.ofNullable(w3cDomElement.getOwnerDocument())
                .map(JaxpDomToImmutableDomConverter::convertDocument)
                .map(d -> d.documentElement().namespaceScope())
                .orElse(NamespaceScope.empty());
        return JaxpDomToImmutableDomConverter.convertElement(w3cDomElement, nsScope);
    }

    private org.w3c.dom.Element toW3cDomElement(GreenNodes.Element element, org.w3c.dom.Document w3cDocument, NamespaceScope nsScope) {
        return ImmutableDomToJaxpDomConverter.convertElement(element, w3cDocument, nsScope);
    }
}
