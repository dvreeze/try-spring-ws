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
import module java.xml;
import eu.cdevreeze.tryspringws.usingpayloadmapping.countryinfoservice.data.Continent;
import eu.cdevreeze.tryspringws.usingpayloadmapping.countryinfoservice.data.Country;
import eu.cdevreeze.tryspringws.usingpayloadmapping.countryinfoservice.generated.jaxb.*;
import eu.cdevreeze.tryspringws.usingpayloadmapping.countryinfoservice.service.CountryService;
import jakarta.xml.bind.JAXBElement;
import org.springframework.ws.server.endpoint.annotation.Endpoint;
import org.springframework.ws.server.endpoint.annotation.PayloadRoot;
import org.springframework.ws.server.endpoint.annotation.RequestPayload;
import org.springframework.ws.server.endpoint.annotation.ResponsePayload;

import static eu.cdevreeze.tryspringws.usingpayloadmapping.countryinfoservice.data.Constants.NS;

/**
 * Country info SOAP web service endpoint.
 * <p>
 * Note: First I tried to work with regular W3C DOM elements as requests and responses, but they are
 * a hassle. This DOM model even predates the arrival of XML namespaces, which shows in the fact that
 * an {@link org.w3c.dom.Element} cannot even be asked for its in-scope namespaces.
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
    public JAXBElement<ListOfCountryNamesByNameResponseType> getListOfCountries(
            @RequestPayload JAXBElement<ListOfCountryNamesByNameType> request
    ) {
        List<Country> countries = countryService.getCountries();

        ObjectFactory factory = new ObjectFactory();

        ListOfCountryNamesByNameResponseType countryNames = factory.createListOfCountryNamesByNameResponseType();
        ArrayOfCountryNames arrayOfCountryNames = factory.createArrayOfCountryNames();
        arrayOfCountryNames.getTCountryCodeAndName().addAll(
                countries.stream()
                        .map(c -> {
                            var v = factory.createCountryCodeAndName();
                            v.setSISOCode(c.alpha2Code());
                            v.setSName(c.name());
                            return v;
                        })
                        .toList()
        );
        countryNames.setListOfCountryNamesByNameResult(arrayOfCountryNames);

        return factory.createListOfCountryNamesByNameResponse(countryNames);
    }

    @PayloadRoot(localPart = "ListOfContinentsByName", namespace = NS)
    @ResponsePayload
    public JAXBElement<ListOfContinentsByNameResponseType> getListOfContinents(
            @RequestPayload JAXBElement<ListOfContinentsByNameType> request
    ) {
        List<Continent> continents = countryService.getContinents();

        ObjectFactory factory = new ObjectFactory();

        ListOfContinentsByNameResponseType continentNames = factory.createListOfContinentsByNameResponseType();
        ArrayOfContinents arrayOfContinentNames = factory.createArrayOfContinents();
        arrayOfContinentNames.getTContinent().addAll(
                continents.stream()
                        .map(c -> {
                            var v = factory.createContinent();
                            v.setSCode(c.code());
                            v.setSName(c.name());
                            return v;
                        })
                        .toList()
        );
        continentNames.setListOfContinentsByNameResult(arrayOfContinentNames);

        return factory.createListOfContinentsByNameResponse(continentNames);
    }
}
