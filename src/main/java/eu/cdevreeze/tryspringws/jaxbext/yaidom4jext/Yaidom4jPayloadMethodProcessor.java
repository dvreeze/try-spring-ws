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

package eu.cdevreeze.tryspringws.jaxbext.yaidom4jext;

import module java.base;
import module java.xml;
import eu.cdevreeze.yaidom4j.dom.Document;
import eu.cdevreeze.yaidom4j.dom.Element;
import eu.cdevreeze.yaidom4j.dom.GreenNodes;
import eu.cdevreeze.yaidom4j.parse.ImmutableDomResult;
import eu.cdevreeze.yaidom4j.print.ImmutableDomSource;
import org.springframework.core.MethodParameter;
import org.springframework.ws.server.endpoint.adapter.method.AbstractPayloadSourceMethodProcessor;

/**
 * Subclass of {@link AbstractPayloadSourceMethodProcessor} for yaidom4j {@link Element} payloads.
 * <p>
 * Heavily inspired by Spring's subclasses of {@link AbstractPayloadMethodProcessor}.
 *
 * @author Chris de Vreeze
 */
public class Yaidom4jPayloadMethodProcessor extends AbstractPayloadSourceMethodProcessor {

    @Override
    protected Object resolveRequestPayloadArgument(MethodParameter parameter, Source requestPayload) throws TransformerException {
        return doResolveRequestPayloadArgument(requestPayload);
    }

    @Override
    protected Source createResponsePayload(MethodParameter returnType, Object returnValue) {
        return doCreateResponsePayload((Element) returnValue);
    }

    @Override
    protected boolean supportsRequestPayloadParameter(MethodParameter parameter) {
        return supports(parameter);
    }

    @Override
    protected boolean supportsResponsePayloadReturnType(MethodParameter returnType) {
        return supports(returnType);
    }

    private Element doResolveRequestPayloadArgument(Source requestPayload) throws TransformerException {
        if (requestPayload instanceof ImmutableDomSource) {
            return ((ImmutableDomSource) requestPayload).getDocument().documentElement();
        }
        // Special-casing a DOMSource is hard, because a W3C DOM Element does not know its in-scope namespaces
        // We have no other option than to transform
        ImmutableDomResult result = new ImmutableDomResult();
        transform(requestPayload, result);
        return result.getDocument().documentElement();
    }

    private Source doCreateResponsePayload(Element returnValue) {
        GreenNodes.Document doc = new GreenNodes.Document(Optional.empty(), List.of(returnValue.greenTreeNode()));
        return new ImmutableDomSource(new Document(doc));
    }

    private boolean supports(MethodParameter parameter) {
        return Element.class.equals(parameter.getParameterType());
    }
}
