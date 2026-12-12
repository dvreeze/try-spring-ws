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

import eu.cdevreeze.tryspringws.usingpayloadmapping.countryinfoservice.data.Constants;
import eu.cdevreeze.tryspringws.usingpayloadmapping.jaxbext.yaidom4jext.Yaidom4jFallbackPayloadMethodProcessor;
import eu.cdevreeze.tryspringws.usingpayloadmapping.jaxbext.yaidom4jext.Yaidom4jPayloadMethodProcessor;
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
        interceptors.add(countryWebServiceValidator());
        interceptors.add(countryWebService2Validator());
        interceptors.add(countryWebService3Validator());
    }

    private SoapEnvelopeLoggingInterceptor soapEnvelopeLoggingInterceptor() {
        var interceptor = new SoapEnvelopeLoggingInterceptor();
        interceptor.setLogRequest(true);
        interceptor.setLogResponse(true);
        interceptor.setLogFault(true);
        return interceptor;
    }

    private PayloadRootSmartSoapEndpointInterceptor countryWebServiceValidator() {
        String localName = null;
        return new PayloadRootSmartSoapEndpointInterceptor(
                countryWebServicePayloadValidatingInterceptor(),
                Constants.NS,
                localName // PayloadRootSmartSoapEndpointInterceptor misses JSpecify annotations
        );
    }

    private PayloadRootSmartSoapEndpointInterceptor countryWebService2Validator() {
        String localName = null;
        return new PayloadRootSmartSoapEndpointInterceptor(
                countryWebService2PayloadValidatingInterceptor(),
                Constants.NS2,
                localName // PayloadRootSmartSoapEndpointInterceptor misses JSpecify annotations
        );
    }

    private PayloadRootSmartSoapEndpointInterceptor countryWebService3Validator() {
        String localName = null;
        return new PayloadRootSmartSoapEndpointInterceptor(
                countryWebService3PayloadValidatingInterceptor(),
                Constants.NS3,
                localName // PayloadRootSmartSoapEndpointInterceptor misses JSpecify annotations
        );
    }

    private PayloadValidatingInterceptor countryWebServicePayloadValidatingInterceptor() {
        PayloadValidatingInterceptor validator = new PayloadValidatingInterceptor();
        validator.setXsdSchema(countryWebServiceXsdSchema());
        validator.setValidateRequest(true);
        // NOTE: Response validation takes place, but the response is sent anyway.
        validator.setValidateResponse(true);
        return validator;
    }

    private PayloadValidatingInterceptor countryWebService2PayloadValidatingInterceptor() {
        PayloadValidatingInterceptor validator = new PayloadValidatingInterceptor();
        validator.setXsdSchema(countryWebService2XsdSchema());
        validator.setValidateRequest(true);
        // NOTE: Response validation takes place, but the response is sent anyway.
        validator.setValidateResponse(true);
        return validator;
    }

    private PayloadValidatingInterceptor countryWebService3PayloadValidatingInterceptor() {
        PayloadValidatingInterceptor validator = new PayloadValidatingInterceptor();
        validator.setXsdSchema(countryWebService3XsdSchema());
        validator.setValidateRequest(true);
        // NOTE: Response validation takes place, but the response is sent anyway.
        validator.setValidateResponse(true);
        return validator;
    }

    private ClassPathResource countryWebServiceWsdl11Resource() {
        return new ClassPathResource("META-INF/wsdl/CountryInfoService.wsdl");
    }

    private ClassPathResource countryWebServiceXsdResource() {
        return new ClassPathResource("META-INF/wsdl/CountryInfoService.xsd");
    }

    private ClassPathResource countryWebService2Wsdl11Resource() {
        return new ClassPathResource("META-INF/wsdl/CountryInfoService2.wsdl");
    }

    private ClassPathResource countryWebService2XsdResource() {
        return new ClassPathResource("META-INF/wsdl/CountryInfoService2.xsd");
    }

    private ClassPathResource countryWebService3Wsdl11Resource() {
        return new ClassPathResource("META-INF/wsdl/CountryInfoService3.wsdl");
    }

    private ClassPathResource countryWebService3XsdResource() {
        return new ClassPathResource("META-INF/wsdl/CountryInfoService3.xsd");
    }

    @Bean
    public Wsdl11Definition countryWebServiceWsdl11Definition() {
        Resource wsdlResource = countryWebServiceWsdl11Resource();
        var wsdl = new SimpleWsdl11Definition(wsdlResource);
        wsdl.setName("CountryInfoService");
        return wsdl;
    }

    @Bean
    public XsdSchema countryWebServiceXsdSchema() {
        Resource xsdResource = countryWebServiceXsdResource();
        var xsd = new SimpleXsdSchema(xsdResource);
        xsd.setName("CountryInfoService");
        return xsd;
    }

    @Bean
    public Wsdl11Definition countryWebService2Wsdl11Definition() {
        Resource wsdlResource = countryWebService2Wsdl11Resource();
        var wsdl = new SimpleWsdl11Definition(wsdlResource);
        wsdl.setName("CountryInfoService2");
        return wsdl;
    }

    @Bean
    public XsdSchema countryWebService2XsdSchema() {
        Resource xsdResource = countryWebService2XsdResource();
        var xsd = new SimpleXsdSchema(xsdResource);
        xsd.setName("CountryInfoService2");
        return xsd;
    }

    @Bean
    public Wsdl11Definition countryWebService3Wsdl11Definition() {
        Resource wsdlResource = countryWebService3Wsdl11Resource();
        var wsdl = new SimpleWsdl11Definition(wsdlResource);
        wsdl.setName("CountryInfoService3");
        return wsdl;
    }

    @Bean
    public XsdSchema countryWebService3XsdSchema() {
        Resource xsdResource = countryWebService3XsdResource();
        var xsd = new SimpleXsdSchema(xsdResource);
        xsd.setName("CountryInfoService3");
        return xsd;
    }
}
