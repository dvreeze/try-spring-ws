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

package eu.cdevreeze.tryspringws.countryinfoservice.service;

import module java.base;
import eu.cdevreeze.tryspringws.countryinfoservice.data.Continent;
import eu.cdevreeze.tryspringws.countryinfoservice.data.Country;
import org.springframework.stereotype.Service;

/**
 * Country info service implementation.
 *
 * @author Chris de Vreeze
 */
@Service
public class CountryServiceImpl implements CountryService {

    public List<Country> getCountries() {
        return Stream.of(
                new Country("AX", "Åland Islands"),
                new Country("AF", "Afghanistan"),
                new Country("AL", "Albania"),
                new Country("DZ", "Algeria"),
                new Country("AS", "American Samoa"),
                new Country("AD", "Andorra"),
                new Country("AO", "Angola"),
                new Country("AI", "Anguilla"),
                new Country("AQ", "Antarctica")
                // etc. etc.
        ).toList();
    }

    public List<Continent> getContinents() {
        return Stream.of(
                new Continent("AF", "Africa"),
                new Continent("AN", "Antarctica"),
                new Continent("AS", "Asia"),
                new Continent("EU", "Europe"),
                new Continent("OC", "Oceania"),
                new Continent("AM", "The Americas")
        ).toList();
    }
}
