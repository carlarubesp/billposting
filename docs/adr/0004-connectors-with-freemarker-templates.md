# 0004. Camunda Connect HTTP and SOAP connectors with FreeMarker envelope templates

- Status: Accepted (documented retroactively on 2026-12-06; decided for v0.1.0)
- Date: 2026-06
- Deciders: Carla Rubio Espiñeira

## Context and problem statement

The process calls two JSON services (`GET /user/{username}`,
`GET /zones/{format}`) and three operations of a SOAP service
(`availability`, `confirmation`, `cancellation`). The course required
communication with external services "by using connectors", and recommended
templates for complex connector inputs.

The question is how each call is declared in the process, how SOAP envelopes
are built and where the responses are parsed.

## Decision drivers

- Course requirement: connectors for every external call.
- Course recommendation: templates for complex inputs such as SOAP envelopes.
- Calls visible as service tasks in the BPMN diagram.
- Keep XML out of Java string concatenation.

## Considered options

1. Camunda Connect (`http-connector`, `soap-http-connector`) configured in the
   BPMN, SOAP envelopes rendered from FreeMarker templates, responses parsed
   with Spin in separate tasks.
2. JavaDelegates calling the services with Spring's `RestTemplate` and a JAX-WS
   client generated from the WSDL.
3. Connectors with the SOAP envelope written inline in the BPMN.

## Decision outcome

Chosen option: **Camunda Connect connectors with FreeMarker templates**
(`templates/availability-envelope.ftl`, `confirm-envelope.ftl`,
`cancel-envelope.ftl`), because it follows the course requirement and
recommendation, keeps each call as a visible task in the diagram, and keeps
the envelopes as readable XML files.

Each connector stores the raw response in a variable (a one-line JavaScript
output script, `response`). A following task parses it with Spin through
`BillpostingService` (`parseUser`, `extractRequestId`, `parseBill`), or with
Jackson in `SelectZonesDelegate`.

### Consequences

- Good: every external call appears in the diagram and in Cockpit, with its
  input and output variables.
- Good: envelopes are templates with placeholders, easy to compare with the
  WSDL in `src/main/resources/wsdl/`.
- Bad: the service URLs are hard-coded in the BPMN (`http://localhost:9080`,
  `:9090`, `:8888`). `application.yml` defines `external.services.*`, but
  nothing reads it, so the process cannot run against other hosts (for example
  in Docker) without editing the diagram.
- Bad: the availability call uses `/postingservice/postingservice` while
  confirmation and cancellation use `/postingservice`. The inconsistency is
  not documented.
- Bad: every call needs two tasks (call and parse), so the diagram doubles in
  size and the raw response strings stay in the process variables.
- Bad: the output scripts and the *Print Cancellation* task are JavaScript,
  which ties the engine to Nashorn and therefore to Java 8 to 14 (ADR-0002).
- Bad: connectors have no timeout, retry or error mapping configured; a
  non-2xx answer is not detected until parsing fails.

## Pros and cons of the options

### JavaDelegates with RestTemplate and JAX-WS

- Good: typed clients, timeouts and retries in Java, easy to unit test.
- Bad: does not meet the course requirement; calls become opaque Java code
  instead of configured tasks.

### Inline SOAP envelopes in the BPMN

- Good: no extra files.
- Bad: XML inside XML, hard to read and edit in the Modeler.

## Links

- `src/main/resources/processes/billposting.bpmn`
- `src/main/resources/templates/`
- `src/main/java/it/univaq/disim/bpd/billposting/service/BillpostingService.java`
