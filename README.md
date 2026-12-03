# Try-Spring-WS

Trying out Spring-WS for SOAP web services described by WSDL documents.

Some relevant links about this topic (WSDL, SOAP, Spring-WS etc.) are:

* [Which WSDL](https://developer.ibm.com/articles/ws-whichwsdl/)
* [WSDL Basics](https://learning.sap.com/courses/devoloping-soap-web-services-on-sap-erp/explaining-wsdl-basics_c529eee3-752c-4a2e-a2d4-9974a1700b44)
* [Spring-WS](https://docs.spring.io/spring-ws/docs/current/reference/html/)
* [Producing SOAP web service with Spring-Ws](https://spring.io/guides/gs/producing-web-service)
* [Spring-WS API documentation](https://docs.spring.io/spring-ws/docs/current/api/)

## Testing web services manually

To test the web services there are some test SOAP XML messages. Send them to the endpoint(s) like so:

```bash
curl --header "Content-Type: text/xml" \
  -d @src/test/resources/sample-request-ListOfContinentsByName.xml \
  http://localhost:8080/services/CountryInfoService > /tmp/ListOfContinentsByName-output.xml

xmllint --format /tmp/ListOfContinentsByName-output.xml
```

or:

```bash
curl --header "Content-Type: text/xml" \
  -d @src/test/resources/sample-request-ListOfCountryNamesByName.xml \
  http://localhost:8080/services/CountryInfoService > /tmp/ListOfCountryNamesByName-output.xml

xmllint --format /tmp/ListOfCountryNamesByName-output.xml
```

The WSDL of that endpoint can be found at "http://localhost:8080/services/CountryInfoService.wsdl".
