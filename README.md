# Public billposting service

A Spring Boot application with an embedded Camunda BPMN engine 
that allows users to book public billboard spaces across 
multiple cities.

---

## Prerequisites
|      Tool       | Version |            Purpose             |
|:---------------:|:-------:|:------------------------------:|
|      Java       |    8    |      Run this application      |
| Docker Compose  |   v2    | Run the external mock services |
| Camunda Modeler | Latest  |   View/edit the BPMN diagram   |
|      Bruno      | Latest  |   Test the application APIs    |

Maven is not needed: the Maven Wrapper (`./mvnw`) downloads the pinned
version on first use.

The three external services (user-service, zones-service and the SOAP
posting-service) run as [WireMock](https://wiremock.org/) mocks defined in
[`mocks/`](mocks/README.md). They replace the course jars, which are course
material and are not part of this repository.

---

## How to run
### 1. Start the external services
```bash
docker compose up -d --wait     # user-service on 9080, zones-service on 9090, posting-service on 8888
```

Stop them with `docker compose down`. See [`mocks/README.md`](mocks/README.md)
for what each mock answers and how it differs from the course services.

### 2. Build and run the application
```bash
./mvnw clean install
./mvnw spring-boot:run          # starts on port 8080
```

### 3. Access the Camunda Cockpit
- URL: http://localhost:8080/camunda
- Username: admin
- Password: admin

### 4. Run the Bruno requests
Running the already prepared Bruno requests.

---

## Project Structure
```
├── docs/
│   └── adr/
├── mocks/
│   ├── posting-service/
│   ├── user-service/
│   └── zones-service/
├── postman/
│   └── billposting-collection.json
├── src/
│   ├── main/
│   │   ├── java/it/univaq/disim/bpd/billposting/
│   │   │   ├── api/
│   │   │   │   ├── dto/
│   │   │   │   ├── BillpostingController.java
│   │   │   │   └── DecisionController.java
│   │   │   ├── delegate/
│   │   │   ├── exception/
│   │   │   ├── model/
│   │   │   ├── service/
│   │   │   └── BillpostingApplication.java
│   │   └── resources/
│   │       ├── processes/
│   │       ├── requests/
│   │       ├── templates/
│   │       ├── wsdl/
│   │       └── application.yml
├── .gitignore
├── CHANGELOG.md
├── compose.yaml
├── CONTRIBUTING.md
├── pom.xml
└── README.md
```

---

## BPMN Process

### Overview

The business logic of this application is entirely orchestrated by a **Camunda
BPMN 2.0 process** (file: `billposting.bpmn`, process ID: `billposting-process`). When a booking request arrives, the
engine instantiates a new process instance and drives it through every step
automatically, from user validation to the final confirmation or cancellation,
without any manual routing code in Java.

The process is divided into three logical phases.

### Step 1: Request & zone proposal
This phase begins the moment the client calls `POST /api/request` and ends
when the application sends back a list of proposed billboard zones.

```
[Start Event] ──► [Get User & Parse Data] ──► [Get Zone List] ──► [Select Zones] ──► [Check Availability & Parse]
```

| Step                         | Type                                 | Description                                                                                                                                                                                                |
|------------------------------|--------------------------------------|------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| **Request availability**     | Message Start Event                  | A new process instance is created by the `BillpostingController` triggering the `RequestAvailabilityMessage`. Incoming variables are stored in the engine.                                                 |
| **Get User & Parse Data**    | Service Tasks                        | Calls `user-service` (port 9080) via an HTTP Connector. The JSON response is parsed into a `User` object by `BillpostingService`.                                                                          |
| **Get Zone List**            | Service Task                         | Calls `zones-service` (port 9090) via an HTTP Connector to retrieve the full list of billboard zones available for the requested format.                                                                   |
| **Select Zones**             | Service Task → `SelectZonesDelegate` | Applies the `SelectionStrategy` chosen by the user (delegating to `ZoneSelectionService`) to filter and select zones that fit the budget. The chosen zones and total price are saved as process variables. |
| **Check Availability**       | Service Task                         | Sends a SOAP request to `posting-service` (port 8888) using the `availability-envelope.ftl` FreeMarker template containing the selected zones.                                                             |
| **Parse Availability**       | Service Task                         | Extracts the `requestId` from the SOAP XML response and saves it as a process variable.                                                                                                                    |

After Parse Availability, the `BillpostingController` reads the generated 
variables (`requestId`, `selectedZonesResponse`, `totalPrice`) and returns them 
to the client as a `BookingResponseDTO`.

### Step 2: Waiting for the user decision

After step 1 completes, the BPMN engine reaches an
**Intermediate Message Catch Event** called `Wait for Decision`.

```
[Return Proposal] ──► [Message Catch Event: Wait for Decision] ──► Step 3
```

The process instance is now suspended inside the Camunda engine database. 
It holds no threads and consumes no CPU. It will remain in this state until 
it receives a `DecisionMessage` correlated by the `requestId`.

### Step 3: Decision processing

This phase is triggered when the client calls `POST /api/decision`. An
Exclusive Gateway branches the flow based on the value of the `decision`
field.

```
                              ┌─ 'confirm' ─► [Confirm Request] ──► [Parse Bill] ──► [Write On File] ──► [Order Confirmed]
[Wait for Decision] ──► [?] ──┤
                              └─ 'cancel' ──► [Cancel Request] ──► [Print Cancellation] ───────────────► [Order Cancelled]
```

| Step                    | Type                                 | Description                                                                                                                                         |
|-------------------------|--------------------------------------|-----------------------------------------------------------------------------------------------------------------------------------------------------|
| **Exclusive Gateway**   | Excelusive Gateway                   | Reads the decision process variable set by the `DecisionController`. Routes to the Confirm or Cancel branch.                                        |
| **Confirm Request**     | Service Task                         | Sends a **SOAP** request to `posting-service` using the `confirm-envelope.ftl` template. The external service replies with the billing information. |
| **Parse Bill**          | Service Task                         | Parses the SOAP XML response into a `Bill` object using `BillpostingService`.                                                                       |
| **Write On File**       | Service Task → `WriteOnFileDelegate` | Generates a .txt file inside `src/main/resources/requests` with the complete booking details, user info, and bill.                                  |
| **Cancel Request**      | Service Task                         | Sends a SOAP cancellation to `posting-service` using the `cancel-envelope.ftl` template.                                                            |
| **Print Cancellation**  | Script Task                          | Prints a cancellation notice with the `requestId` and `username` to the standard output.                                                            |
| **End Event**           | End Event                            | The process reaches either Order Confirmed or Order Cancelled and is marked as completed.                                                           |

---

## Main API Endpoints

### Overview

The application exposes **two REST endpoints** that act as entry and
continuation points for the BPMN process. All communication with external
services (`user-service`, `zones-service`, `posting-service`) happens
internally over HTTP/SOAP, the client never calls those services directly.

### POST /api/request

Submits a new billboard booking request and starts a BPMN process instance. 
The response contains a `requestId` generated by the external posting service, 
which the client must store and use when calling `/api/decision`.

#### Request body (BookingRequestDTO)
```json
{
  "username": "mariorossi",
  "cities": [
    "L'Aquila"
  ],
  "maxPrices": {
    "L'Aquila": 60.0
  },
  "posterFormat": "60x80",
  "strategy": "expensive"
}
```

#### Response body (BookingResponseDTO)
```json
{
  "requestId": "03NzgXNyQE",
  "selectedZones": {
    "L'Aquila": [
      {
        "id": 1,
        "name": "Center",
        "city": "L'Aquila",
        "price": 12.0
      }
    ]
  },
  "totalPrice": 12.0
}
```

#### Error responses
| HTTP Status                  | Condition                                                                                                 |
|------------------------------|-----------------------------------------------------------------------------------------------------------|
| `400 Bad Request`            | Missing or invalid fields in the request body (e.g., empty cities or missing max prices).                 |
| `422 Unprocessable Entity`   | Business logic failure (e.g., user not found in user-service or incomplete data returned by the process). |
| `500 Internal Server Error`  | Unexpected failure communicating with an external service or within the Camunda engine.                   |

### POST /api/decision

Submits the user's accept or reject decision for the proposed zones. This call resumes
the suspended Camunda process instance via message correlation (DecisionMessage) and 
triggers either the booking confirmation or the cancellation branch of the BPMN.

#### Request body (DecisionRequestDTO)
```json
{
  "requestId": "03NzgXNyQE",
  "decision": "confirm"
}
```

#### Response body (DecisionResponseDTO)

If the decision is `confirm`:

```json
{
  "accountHolder": "RSSMRA90A01E897Z",
  "invoiceNumber": "2057718223",
  "amountDue": 21.2
}
```

If the decision is `cancel`:
```json
{}
```

#### Error responses
| HTTP Status                 | Condition                                                               |
|:----------------------------|:------------------------------------------------------------------------|
| `400 Bad Request`           | The decision value is missing or is not confirm/cancel.                 |
| `404 Not Found`             | No active process instance found for the given `requestId`.             |
| `500 Internal Server Error` | Unexpected failure (e.g., database connection or SOAP service timeout). |

---

## Design Decisions

* **Zone Selection Strategy**: The selection logic is encapsulated within the `ZoneSelectionService`, 
keeping it decoupled from both the API and the BPMN flow. This allows new strategies (e.g., 
*cheap* & *expensive*) to be easily specified by the client without modifying the controller.

* **Write to File (`WriteOnFileDelegate`)**: The physical file generation runs as the final task in the 
Camunda process. Generates a unique .txt file (request_<requestId>.txt) inside the folder src/main/resources/requests.
This ensures the booking receipt is **only written** if the SOAP confirmation with the 
external service was completely successful.

* **REST vs SOAP (Anti-Corruption Layer)**: Even though the system communicates internally with legacy 
services via SOAP, it exposes REST/JSON endpoints to the outside world. This shields clients 
from XML complexity and greatly simplifies testing (e.g., using Bruno or Postman).

* **Message Correlation & Concurrency**: To safely handle asynchronous decisions from multiple users, 
the application uses Camunda's native **message correlation**. By passing the `requestId` to the 
`/api/decision` endpoint, the engine perfectly resumes the correct instance. This prevents data overlap 
between concurrent users without requiring manual thread locks in Java.

---

## Note on Domain Models
To guarantee a perfect match with the schemas returned by user-service.jar
and zones-service.jar, the classes User.java and Zone.java were generated using
[jsonschema2pojo](https://www.jsonschema2pojo.org/).

Bill.java was generated following the schema of the other two.

---

## Author
Carla Rubio Espiñeira  
Business Process Development  
Università degli Studi dell'Aquila  
Professor: Massimo Tivoli