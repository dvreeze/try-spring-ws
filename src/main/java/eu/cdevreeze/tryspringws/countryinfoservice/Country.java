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

import eu.cdevreeze.yaidom4j.dom.GreenNodes;

import javax.xml.namespace.QName;

import static eu.cdevreeze.tryspringws.countryinfoservice.Constants.NS;
import static eu.cdevreeze.yaidom4j.dom.GreenNodes.elem;
import static eu.cdevreeze.yaidom4j.dom.GreenNodes.text;

/**
 * Immutable country DTO.
 *
 * @author Chris de Vreeze
 */
public record Country(String isoCode, String name) {

    public GreenNodes.Element toXml(String namespace) {
        return elem(new QName(namespace, "tCountryCodeAndName"))
                .plusChild(elem(new QName(namespace, "sISOCode")).plusChild(text(isoCode)))
                .plusChild(elem(new QName(namespace, "sName")).plusChild(text(name)));
    }
}
