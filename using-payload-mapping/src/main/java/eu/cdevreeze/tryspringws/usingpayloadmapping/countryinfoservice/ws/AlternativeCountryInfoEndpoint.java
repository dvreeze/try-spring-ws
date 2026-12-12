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

import module java.base;
import eu.cdevreeze.tryspringws.usingpayloadmapping.countryinfoservice.data.Continent;
import eu.cdevreeze.tryspringws.usingpayloadmapping.countryinfoservice.data.Country;
import eu.cdevreeze.tryspringws.usingpayloadmapping.countryinfoservice.service.CountryService;
import eu.cdevreeze.yaidom4j.core.NamespaceScope;
import eu.cdevreeze.yaidom4j.dom.Document;
import eu.cdevreeze.yaidom4j.dom.Element;
import eu.cdevreeze.yaidom4j.dom.GreenNodes;
import org.springframework.ws.server.endpoint.annotation.Endpoint;
import org.springframework.ws.server.endpoint.annotation.PayloadRoot;
import org.springframework.ws.server.endpoint.annotation.RequestPayload;
import org.springframework.ws.server.endpoint.annotation.ResponsePayload;

import javax.xml.namespace.QName;

import static eu.cdevreeze.tryspringws.usingpayloadmapping.countryinfoservice.data.Constants.NS2;
import static eu.cdevreeze.yaidom4j.dom.GreenNodes.elem;

/**
 * Country info SOAP web service endpoint, using yaidom4j.
 *
 * @author Chris de Vreeze
 */
@Endpoint
public class AlternativeCountryInfoEndpoint {

    private final CountryService countryService;

    public AlternativeCountryInfoEndpoint(final CountryService countryService) {
        this.countryService = countryService;
    }

    @PayloadRoot(localPart = "ListOfCountryNamesByName", namespace = NS2)
    @ResponsePayload
    public Element getCountries(@RequestPayload Element request) {
        List<Country> countries = countryService.getCountries();

        GreenNodes.Element response = elem(new QName(NS2, "ListOfCountryNamesByNameResponse", "tns"))
                .plusChild(
                        elem(new QName("", "ListOfCountryNamesByNameResult"))
                                .plusChildren(
                                        countries.stream()
                                                .map(v -> v.toXml().asCanBeChild())
                                                .toList()
                                )
                ).withParentScopeIgnoringDefaultNS(NamespaceScope.of("tns", NS2));

        return new Document(GreenNodes.Document.of(response)).documentElement();
    }

    @PayloadRoot(localPart = "ListOfContinentsByName", namespace = NS2)
    @ResponsePayload
    public Element getContinents(@RequestPayload Element request) {
        List<Continent> continents = countryService.getContinents();

        GreenNodes.Element response = elem(new QName(NS2, "ListOfContinentsByNameResponse", "tns"))
                .plusChild(
                        elem(new QName("", "ListOfContinentsByNameResult"))
                                .plusChildren(
                                        continents.stream()
                                                .map(v -> v.toXml().asCanBeChild())
                                                .toList()
                                )
                ).withParentScopeIgnoringDefaultNS(NamespaceScope.of("tns", NS2));

        return new Document(GreenNodes.Document.of(response)).documentElement();
    }
}
