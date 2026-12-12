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

package eu.cdevreeze.tryspringws.usingpayloadmapping.jaxbext.yaidom4jext;

import module java.base;
import module java.xml;
import eu.cdevreeze.yaidom4j.dom.GreenNodes;
import eu.cdevreeze.yaidom4j.io.DocumentProducingSaxHandler;
import eu.cdevreeze.yaidom4j.io.ImmutableDomToJaxpDomConverter;
import org.springframework.core.MethodParameter;
import org.springframework.ws.server.endpoint.adapter.method.AbstractPayloadSourceMethodProcessor;

/**
 * Subclass of {@link AbstractPayloadSourceMethodProcessor} for yaidom4j {@link GreenNodes.Element} payloads,
 * as a low tech fallback implementation as alternative to {@link Yaidom4jPayloadMethodProcessor}.
 * Note that this class concerns {@link GreenNodes.Element} instead of {@link eu.cdevreeze.yaidom4j.dom.Element},
 * so both payload method processors can easily be used at the same time for different endpoints.
 * <p>
 * Heavily inspired by Spring's subclasses of {@link AbstractPayloadMethodProcessor}.
 *
 * @author Chris de Vreeze
 */
public class Yaidom4jFallbackPayloadMethodProcessor extends AbstractPayloadSourceMethodProcessor {

    @Override
    protected Object resolveRequestPayloadArgument(MethodParameter parameter, Source requestPayload) throws TransformerException {
        return doResolveRequestPayloadArgument(requestPayload);
    }

    @Override
    protected Source createResponsePayload(MethodParameter returnType, Object returnValue) {
        return doCreateResponsePayload((GreenNodes.Element) returnValue);
    }

    @Override
    protected boolean supportsRequestPayloadParameter(MethodParameter parameter) {
        return supports(parameter);
    }

    @Override
    protected boolean supportsResponsePayloadReturnType(MethodParameter returnType) {
        return supports(returnType);
    }

    private GreenNodes.Element doResolveRequestPayloadArgument(Source requestPayload) throws TransformerException {
        DocumentProducingSaxHandler saxHandler = new DocumentProducingSaxHandler();
        transform(requestPayload, new SAXResult(saxHandler));
        return saxHandler.resultingDocument().documentElement().greenTreeNode();
    }

    private Source doCreateResponsePayload(GreenNodes.Element returnValue) {
        // Somewhat inefficient
        GreenNodes.Document doc = GreenNodes.Document.of(returnValue);
        DocumentBuilderFactory dbf = DocumentBuilderFactory.newNSInstance();
        org.w3c.dom.Document w3cDomDoc = ImmutableDomToJaxpDomConverter.convertDocument(doc, dbf);
        return new DOMSource(w3cDomDoc);
    }

    private boolean supports(MethodParameter parameter) {
        return GreenNodes.Element.class.equals(parameter.getParameterType());
    }
}
