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

package eu.cdevreeze.tryspringws.usingpayloadmapping.countryinfoservice.data;

import eu.cdevreeze.yaidom4j.dom.ElementBuilder;

import javax.xml.namespace.QName;

import static eu.cdevreeze.yaidom4j.dom.NodeBuilder.elem;
import static eu.cdevreeze.yaidom4j.dom.NodeBuilder.text;

/**
 * Immutable country DTO. Besides the country name, it contains the alpha-2 code, alpha-3 code and numeric code,
 * following the <a href="https://nl.wikipedia.org/wiki/ISO_3166-1">ISO 3166-1</a> standard.
 *
 * @author Chris de Vreeze
 */
public record Country(String alpha2Code, String alpha3Code, int numericCode, String name) {

    /**
     * Converts this record to an {@link ElementBuilder}.
     */
    public ElementBuilder toXml() {
        return elem(new QName("", "tCountryCodeAndName"))
                .plusChild(elem(new QName("", "sISOCode")).plusChild(text(alpha2Code)))
                .plusChild(elem(new QName("", "sName")).plusChild(text(name)));
    }
}
