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

import eu.cdevreeze.yaidom4j.dom.Document;
import eu.cdevreeze.yaidom4j.dom.Element;
import eu.cdevreeze.yaidom4j.parse.DocumentParser;
import eu.cdevreeze.yaidom4j.parse.DocumentParsers;
import eu.cdevreeze.yaidom4j.print.DocumentPrinter;
import eu.cdevreeze.yaidom4j.print.DocumentPrinters;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.ws.config.annotation.WsConfigurer;
import org.springframework.ws.server.EndpointInterceptor;
import org.springframework.ws.soap.server.endpoint.interceptor.PayloadValidatingInterceptor;
import org.springframework.ws.wsdl.wsdl11.SimpleWsdl11Definition;
import org.springframework.ws.wsdl.wsdl11.Wsdl11Definition;
import org.springframework.xml.xsd.SimpleXsdSchema;
import org.springframework.xml.xsd.XsdSchema;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static eu.cdevreeze.yaidom4j.dom.Element.hasName;

/**
 * Web service configuration.
 *
 * @author Chris de Vreeze
 */
@Configuration(proxyBeanMethods = false)
public class WebServiceConfig implements WsConfigurer {

    @Override
    public void addInterceptors(List<EndpointInterceptor> interceptors) {
        interceptors.add(countryWebServicePayloadValidatingInterceptor());
    }

    @Bean
    public ClassPathResource countryWebServiceWsdl11Resource() {
        return new ClassPathResource("META-INF/wsdl/CountryInfoService.wsdl");
    }

    @Bean
    public Wsdl11Definition countryWebServiceWsdl11Definition() {
        Resource wsdlResource = countryWebServiceWsdl11Resource();
        return new SimpleWsdl11Definition(wsdlResource);
    }

    @Bean
    public XsdSchema countryWebServiceXsdSchema() {
        ClassPathResource wsdlResource = countryWebServiceWsdl11Resource();
        try {
            DocumentParser docParser = DocumentParsers.builder().removingInterElementWhitespace().build();
            Document doc = docParser.parse(wsdlResource.getURI());

            Element schemaElem = doc.documentElement()
                    .childElementStream(hasName("http://schemas.xmlsoap.org/wsdl/", "types"))
                    .flatMap(tpElem -> tpElem.childElementStream(hasName("http://www.w3.org/2001/XMLSchema", "schema")))
                    .findFirst()
                    .orElseThrow();

            DocumentPrinter docPrinter = DocumentPrinters.instance();
            byte[] schemaElemBytes = docPrinter.print(schemaElem).getBytes(StandardCharsets.UTF_8);

            return new SimpleXsdSchema(new ByteArrayResource(schemaElemBytes), null);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Bean
    public PayloadValidatingInterceptor countryWebServicePayloadValidatingInterceptor() {
        PayloadValidatingInterceptor validator = new PayloadValidatingInterceptor();
        validator.setXsdSchema(countryWebServiceXsdSchema());
        validator.setValidateRequest(true);
        validator.setValidateResponse(true);
        return validator;
    }
}
