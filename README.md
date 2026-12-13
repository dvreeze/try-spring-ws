# Try-Spring-WS

Trying out Spring-WS for SOAP web services described by WSDL documents.

Some relevant links about this topic (WSDL, SOAP, Spring-WS etc.) are:

* [Which WSDL](https://developer.ibm.com/articles/ws-whichwsdl/)
* [WSDL Basics](https://learning.sap.com/courses/devoloping-soap-web-services-on-sap-erp/explaining-wsdl-basics_c529eee3-752c-4a2e-a2d4-9974a1700b44)
* [Spring-WS](https://docs.spring.io/spring-ws/docs/current/reference/html/) (without its support in Spring Boot)
* [Producing SOAP web service with Spring-WS](https://spring.io/guides/gs/producing-web-service)
* [Spring-WS API documentation](https://docs.spring.io/spring-ws/docs/current/api/)
* [Spring Boot explained by Marco Behler](https://www.marcobehler.com/guides/spring-boot-autoconfiguration)

Some relevant Spring Boot `AutoConfiguration` classes in this context are:

* [Spring Boot Class WebServicesAutoConfiguration](https://docs.spring.io/spring-boot/api/java/org/springframework/boot/webservices/autoconfigure/WebServicesAutoConfiguration.html)
* [Spring Boot Class DataSourceAutoConfiguration](https://docs.spring.io/spring-boot/api/java/org/springframework/boot/jdbc/autoconfigure/DataSourceAutoConfiguration.html)
* [Spring Boot Class HibernateJpaAutoConfiguration](https://docs.spring.io/spring-boot/api/java/org/springframework/boot/hibernate/autoconfigure/HibernateJpaAutoConfiguration.html)

## Prerequisites

To run the web services, first make sure to have a Docker container with the appropriate PostgreSQL database
running.

For general instructions on how to get a Dockerized PostgreSQL running, see
[Pagila sample database](https://github.com/devrimgunduz/pagila) for the well-know Pagila test database (running in Docker).

In the container (`docker exec -it postgresql psql -U postgres`), use the following commands to set up the database:

```postgresql
create database countries;

\c countries

create sequence country_id_seq;

create table country (
  id int primary key default nextval('country_id_seq'),
  name varchar(100) not null,
  alpha2code char(2) not null,
  alpha3code char(3) not null,
  numeric int not null
);

insert into country (name, alpha2code, alpha3code, numeric) values ('Afghanistan', 'AF', 'AFG', 4);
insert into country (name, alpha2code, alpha3code, numeric) values ('Albania', 'AL', 'ALB', 8);
insert into country (name, alpha2code, alpha3code, numeric) values ('Algeria', 'DZ', 'DZA', 12);
insert into country (name, alpha2code, alpha3code, numeric) values ('American Samoa', 'AS', 'ASM', 16);
insert into country (name, alpha2code, alpha3code, numeric) values ('Andorra', 'AD', 'AND', 20);
insert into country (name, alpha2code, alpha3code, numeric) values ('Angola', 'AO', 'AGO', 24);
insert into country (name, alpha2code, alpha3code, numeric) values ('Anguilla', 'AI', 'AIA', 660);
insert into country (name, alpha2code, alpha3code, numeric) values ('Antarctica', 'AQ', 'ATA', 10);
insert into country (name, alpha2code, alpha3code, numeric) values ('Åland Islands', 'AX', 'ALA', 248);

create sequence continent_id_seq;

create table continent (
  id int primary key default nextval('continent_id_seq'),
  name varchar(50) not null,
  code char(2) not null
);

insert into continent (name, code) values ('Africa', 'AF');
insert into continent (name, code) values ('Antarctica', 'AN');
insert into continent (name, code) values ('Asia', 'AS');
insert into continent (name, code) values ('Europe', 'EU');
insert into continent (name, code) values ('North America', 'NA');
insert into continent (name, code) values ('South America', 'SA');
insert into continent (name, code) values ('Oceania', 'OC');
```

To use a list of all countries, see [Country Codes](https://www.iban.com/country-codes).

## Testing web services manually

### Using JAXB

First start program `eu.cdevreeze.tryspringws.usingpayloadmapping.TrySpringWsApplication`.

To test the web services there are some test SOAP XML messages. Send them to the endpoint(s) like so:

```bash
curl --header "Content-Type: text/xml" \
  -d @using-payload-mapping/src/test/resources/sample-request-ListOfContinentsByName.xml \
  http://localhost:8080/services/CountryInfoService > /tmp/ListOfContinentsByName-output.xml

xmllint --format /tmp/ListOfContinentsByName-output.xml
```

or:

```bash
curl --header "Content-Type: text/xml" \
  -d @using-payload-mapping/src/test/resources/sample-request-ListOfCountryNamesByName.xml \
  http://localhost:8080/services/CountryInfoService > /tmp/ListOfCountryNamesByName-output.xml

xmllint --format /tmp/ListOfCountryNamesByName-output.xml
```

The WSDL of that endpoint can be found at "http://localhost:8080/services/CountryInfoService.wsdl".

### Using yaidom4j

The preceding endpoint uses JAXB request and response payloads.

The next endpoint is the same, except that it takes and returns [yaidom4j](https://github.com/dvreeze/yaidom4j) payloads.
The preceding "curl" commands become:

```bash
curl --header "Content-Type: text/xml" \
  -d @using-payload-mapping/src/test/resources/sample-request-ListOfContinentsByName2.xml \
  http://localhost:8080/services/CountryInfoService2 > /tmp/ListOfContinentsByName2-output.xml

xmllint --format /tmp/ListOfContinentsByName2-output.xml
```

and:

```bash
curl --header "Content-Type: text/xml" \
  -d @using-payload-mapping/src/test/resources/sample-request-ListOfCountryNamesByName2.xml \
  http://localhost:8080/services/CountryInfoService2 > /tmp/ListOfCountryNamesByName2-output.xml

xmllint --format /tmp/ListOfCountryNamesByName2-output.xml
```

The WSDL of this alternative endpoint can be found at "http://localhost:8080/services/CountryInfoService2.wsdl".

To see validation of requests working (see warnings in the server log and/or use `curl` "verbosely"), try this:

```bash
curl --header "Content-Type: text/xml" -v \
  -d @using-payload-mapping/src/test/resources/sample-request-ListOfCountryNamesByName2-with-error.xml \
  http://localhost:8080/services/CountryInfoService2
```

or, for the first endpoint:

```bash
curl --header "Content-Type: text/xml" -v \
  -d @using-payload-mapping/src/test/resources/sample-request-ListOfCountryNamesByName-with-error.xml \
  http://localhost:8080/services/CountryInfoService
```

### Using yaidom4j "green nodes"

Another alternative endpoint (also using yaidom4j, but using "green node" elements) can be found at
"http://localhost:8080/services/CountryInfoService3.wsdl".

Some requests to that endpoint are:

```bash
curl --header "Content-Type: text/xml" \
  -d @using-payload-mapping/src/test/resources/sample-request-ListOfContinentsByName3.xml \
  http://localhost:8080/services/CountryInfoService3 > /tmp/ListOfContinentsByName3-output.xml

xmllint --format /tmp/ListOfContinentsByName3-output.xml
```

and:

```bash
curl --header "Content-Type: text/xml" \
  -d @using-payload-mapping/src/test/resources/sample-request-ListOfCountryNamesByName3.xml \
  http://localhost:8080/services/CountryInfoService3 > /tmp/ListOfCountryNamesByName3-output.xml

xmllint --format /tmp/ListOfCountryNamesByName3-output.xml
```

and (for an "error request"):

```bash
curl --header "Content-Type: text/xml" -v \
  -d @using-payload-mapping/src/test/resources/sample-request-ListOfCountryNamesByName3-with-error.xml \
  http://localhost:8080/services/CountryInfoService3
```

### Using WS-Addressing

First stop program `eu.cdevreeze.tryspringws.usingpayloadmapping.TrySpringWsApplication`.
Then start program `eu.cdevreeze.tryspringws.usingwsaddressing.TrySpringWsApplication`.

Using WS-Addressing (in combination with yaidom4j) some corresponding requests are:

```bash
curl --header "Content-Type: text/xml" \
  -d @using-ws-addressing/src/test/resources/sample-request-ListOfContinentsByName4.xml \
  http://localhost:8080/services/CountryInfoService4 > /tmp/ListOfContinentsByName4-output.xml

xmllint --format /tmp/ListOfContinentsByName4-output.xml
```

and:

```bash
curl --header "Content-Type: text/xml" \
  -d @using-ws-addressing/src/test/resources/sample-request-ListOfCountryNamesByName4.xml \
  http://localhost:8080/services/CountryInfoService4 > /tmp/ListOfCountryNamesByName4-output.xml

xmllint --format /tmp/ListOfCountryNamesByName4-output.xml
```

and (for "error requests"):

```bash
curl --header "Content-Type: text/xml" -v \
  -d @using-ws-addressing/src/test/resources/sample-request-ListOfCountryNamesByName4-with-wsa-error1.xml \
  http://localhost:8080/services/CountryInfoService4
```

and:

```bash
curl --header "Content-Type: text/xml" -v \
  -d @using-ws-addressing/src/test/resources/sample-request-ListOfCountryNamesByName4-with-wsa-error2.xml \
  http://localhost:8080/services/CountryInfoService4
```
