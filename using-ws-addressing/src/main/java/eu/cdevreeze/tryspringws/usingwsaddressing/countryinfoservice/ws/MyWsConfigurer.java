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

import eu.cdevreeze.tryspringws.usingwsaddressing.countryinfoservice.data.Constants;
import eu.cdevreeze.tryspringws.usingwsaddressing.yaidom4jext.Yaidom4jFallbackPayloadMethodProcessor;
import eu.cdevreeze.tryspringws.usingwsaddressing.yaidom4jext.Yaidom4jPayloadMethodProcessor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.ws.config.annotation.WsConfigurer;
import org.springframework.ws.server.EndpointInterceptor;
import org.springframework.ws.server.endpoint.adapter.method.MethodArgumentResolver;
import org.springframework.ws.server.endpoint.adapter.method.MethodReturnValueHandler;
import org.springframework.ws.soap.server.endpoint.interceptor.PayloadRootSmartSoapEndpointInterceptor;
import org.springframework.ws.soap.server.endpoint.interceptor.PayloadValidatingInterceptor;
import org.springframework.ws.soap.server.endpoint.interceptor.SoapEnvelopeLoggingInterceptor;
import org.springframework.ws.wsdl.wsdl11.SimpleWsdl11Definition;
import org.springframework.ws.wsdl.wsdl11.Wsdl11Definition;
import org.springframework.xml.xsd.SimpleXsdSchema;
import org.springframework.xml.xsd.XsdSchema;

import java.util.List;

/**
 * Web service configuration and {@link WsConfigurer}.
 * <p>
 * Note: the application does not work if the EnableWs annotation is used here. Yes, I know, this annotation
 * is implicitly honored in a Spring Boot application, but I did not expect the explicit use of this annotation
 * to cause silently failing requests to the endpoint (and silently failing GET requests for the WSDL or XSD).
 * <p>
 * In all fairness, the documentation of the EnableWs annotation does warn that only 1 Configuration-annotated
 * class must use this annotation.
 *
 * @author Chris de Vreeze
 */
@Configuration(proxyBeanMethods = false)
public class MyWsConfigurer implements WsConfigurer {

    @Override
    public void addArgumentResolvers(List<MethodArgumentResolver> argumentResolvers) {
        argumentResolvers.add(new Yaidom4jPayloadMethodProcessor());
        argumentResolvers.add(new Yaidom4jFallbackPayloadMethodProcessor());
    }

    @Override
    public void addReturnValueHandlers(List<MethodReturnValueHandler> returnValueHandlers) {
        returnValueHandlers.add(new Yaidom4jPayloadMethodProcessor());
        returnValueHandlers.add(new Yaidom4jFallbackPayloadMethodProcessor());
    }

    @Override
    public void addInterceptors(List<EndpointInterceptor> interceptors) {
        interceptors.add(soapEnvelopeLoggingInterceptor());
        interceptors.add(countryWebService4Validator());
    }

    private SoapEnvelopeLoggingInterceptor soapEnvelopeLoggingInterceptor() {
        var interceptor = new SoapEnvelopeLoggingInterceptor();
        interceptor.setLogRequest(true);
        interceptor.setLogResponse(true);
        interceptor.setLogFault(true);
        return interceptor;
    }

    private PayloadRootSmartSoapEndpointInterceptor countryWebService4Validator() {
        String localName = null;
        return new PayloadRootSmartSoapEndpointInterceptor(
                countryWebService4PayloadValidatingInterceptor(),
                Constants.NS4,
                localName // PayloadRootSmartSoapEndpointInterceptor misses JSpecify annotations
        );
    }

    private PayloadValidatingInterceptor countryWebService4PayloadValidatingInterceptor() {
        PayloadValidatingInterceptor validator = new PayloadValidatingInterceptor();
        validator.setXsdSchema(countryWebService4XsdSchema());
        validator.setValidateRequest(true);
        // NOTE: Response validation takes place, but the response is sent anyway.
        validator.setValidateResponse(true);
        return validator;
    }

    private ClassPathResource countryWebService4Wsdl11Resource() {
        return new ClassPathResource("META-INF/wsdl/CountryInfoService4.wsdl");
    }

    private ClassPathResource countryWebService4XsdResource() {
        return new ClassPathResource("META-INF/wsdl/CountryInfoService4.xsd");
    }

    @Bean
    public Wsdl11Definition countryWebService4Wsdl11Definition() {
        Resource wsdlResource = countryWebService4Wsdl11Resource();
        var wsdl = new SimpleWsdl11Definition(wsdlResource);
        wsdl.setName("CountryInfoService4");
        return wsdl;
    }

    @Bean
    public XsdSchema countryWebService4XsdSchema() {
        Resource xsdResource = countryWebService4XsdResource();
        var xsd = new SimpleXsdSchema(xsdResource);
        xsd.setName("CountryInfoService4");
        return xsd;
    }
}
