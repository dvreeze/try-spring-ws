# Try-Spring-WS

Trying out Spring-WS for SOAP web services described by WSDL documents.

Some relevant links about this topic (WSDL, SOAP, Spring-WS etc.) are:

* [Which WSDL](https://developer.ibm.com/articles/ws-whichwsdl/)
* [WSDL Basics](https://learning.sap.com/courses/devoloping-soap-web-services-on-sap-erp/explaining-wsdl-basics_c529eee3-752c-4a2e-a2d4-9974a1700b44)
* [Spring-WS](https://docs.spring.io/spring-ws/docs/current/reference/html/)
* [Producing SOAP web service with Spring-WS](https://spring.io/guides/gs/producing-web-service)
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

The preceding endpoint uses JAXB request and response payloads.

The next endpoint is the same, except that it takes and returns [yaidom4j](https://github.com/dvreeze/yaidom4j) payloads.
The preceding "curl" commands become:

```bash
curl --header "Content-Type: text/xml" \
  -d @src/test/resources/sample-request-ListOfContinentsByName2.xml \
  http://localhost:8080/services/CountryInfoService2 > /tmp/ListOfContinentsByName2-output.xml

xmllint --format /tmp/ListOfContinentsByName2-output.xml
```

and:

```bash
curl --header "Content-Type: text/xml" \
  -d @src/test/resources/sample-request-ListOfCountryNamesByName2.xml \
  http://localhost:8080/services/CountryInfoService2 > /tmp/ListOfCountryNamesByName2-output.xml

xmllint --format /tmp/ListOfCountryNamesByName2-output.xml
```

The WSDL of this alternative endpoint can be found at "http://localhost:8080/services/CountryInfoService2.wsdl".

To see validation of requests working (see warnings in the server log and/or use `curl` "verbosely"), try this:

```bash
curl --header "Content-Type: text/xml" -v \
  -d @src/test/resources/sample-request-ListOfCountryNamesByName2-with-error.xml \
  http://localhost:8080/services/CountryInfoService2
```

or, for the first endpoint:

```bash
curl --header "Content-Type: text/xml" -v \
  -d @src/test/resources/sample-request-ListOfCountryNamesByName-with-error.xml \
  http://localhost:8080/services/CountryInfoService
```

Another alternative endpoint (also using yaidom4j, but using "green node" elements) can be found at
"http://localhost:8080/services/CountryInfoService3.wsdl".

Some requests to that endpoint are:

```bash
curl --header "Content-Type: text/xml" \
  -d @src/test/resources/sample-request-ListOfContinentsByName3.xml \
  http://localhost:8080/services/CountryInfoService3 > /tmp/ListOfContinentsByName3-output.xml

xmllint --format /tmp/ListOfContinentsByName3-output.xml
```

and:

```bash
curl --header "Content-Type: text/xml" \
  -d @src/test/resources/sample-request-ListOfCountryNamesByName3.xml \
  http://localhost:8080/services/CountryInfoService3 > /tmp/ListOfCountryNamesByName3-output.xml

xmllint --format /tmp/ListOfCountryNamesByName3-output.xml
```

and (for an "error request"):

```bash
curl --header "Content-Type: text/xml" -v \
  -d @src/test/resources/sample-request-ListOfCountryNamesByName3-with-error.xml \
  http://localhost:8080/services/CountryInfoService3
```
