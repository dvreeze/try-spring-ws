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

import org.springframework.context.annotation.Configuration;

/**
 * Web service configuration.
 *
 * @author Chris de Vreeze
 */
@Configuration(proxyBeanMethods = false)
public class WebServiceConfig {

    // No beans yet

    // Without further configuration, the CountryInfoEndpoint WSDL can be found at http://localhost:8080/services/CountryInfoService.wsdl.
}
