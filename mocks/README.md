# External service mocks

The application calls three external services. In the course they were
provided as jars (`user-service.jar`, `zones-service.jar`,
`posting-service.jar`) that need Java 8 and cannot be published. Here they
run as [WireMock](https://wiremock.org/) mocks, started from the repository
root with:

```bash
docker compose up -d --wait
```

| Service | Port | Image | Answers |
|---|---|---|---|
| user-service | 9080 | `wiremock/wiremock:3.13.2` | `GET /user/{username}` |
| zones-service | 9090 | `wiremock/wiremock:3.13.2` | `GET /zones/{format}` |
| posting-service | 8888 | built from [`posting-service/Dockerfile`](posting-service/Dockerfile): WireMock plus [`wiremock-state-extension`](https://github.com/wiremock/wiremock-state-extension) 0.8.2 | SOAP `availability`, `confirmation`, `cancellation`; WSDL |

The ports are the ones the course services used, so the application reaches
the mocks at `localhost` without changes. The images are pinned by digest and
the extension jar by checksum. The WireMock admin API is available on each
port under `/__admin` (for example `http://localhost:8888/__admin/requests`
lists the requests received).

## Data

The data is the same as in the course services, captured from the original
jars on 2026-12-06:

- Users: `mariorossi`, `sarabianchi`, `johndoe` (`user-service/__files/`).
  Any other username returns `404` with an empty body.
- Zones: 15 zones in L'Aquila, Rome and Milan (`zones-service/__files/zones.json`).
  The list is the same for every poster format.

The posting-service mock repeats the zone IDs, cities and prices inside
[`posting-service/mappings/postingservice.json`](posting-service/mappings/postingservice.json)
(to validate zones and compute the amount due). **If you change the zones,
change both files.**

## Posting-service behaviour

Both `/postingservice` and `/postingservice/postingservice` accept the three
operations, as in the original.

| Request | Response |
|---|---|
| `GET /postingservice/postingservice.wsdl` | The original WSDL |
| `availabilityRequest` with valid zones (or none) | `200`, a random `requestId` of 10 letters and digits, `available` = `true`. The applicant's tax code and the sum of the zone prices are stored under that `requestId`. |
| `availabilityRequest` with a zone ID that does not exist, or a zone in another city | `500`, SOAP fault `Invalid selected zones` |
| `confirmationRequest` for a pending `requestId` | `200`, a bill with the tax code as `accountHolder`, a random 10-digit `invoiceNumber` and the stored `amountDue`. The request is then forgotten. |
| `cancelRequest` for a pending `requestId` | `202` with an empty body. The request is forgotten. |
| `confirmationRequest` or `cancelRequest` for an unknown, confirmed or cancelled `requestId` | `500`, SOAP fault `Request ID … does not exist` |

Pending requests live in memory: restarting the container forgets them, as
restarting the original jar did.

## Differences with the original services

The mocks were compared with the original jars (posting-service run on
Java 8) over 207 cases: the three users and an unknown one, two poster
formats, the WSDL, every combination of zones in each city confirmed by two
users, a multi-city booking, invalid zones, and cancellations and
confirmations of unknown, cancelled and confirmed requests on both paths.
Status codes, content types and bodies match, with random IDs normalised,
except for one difference:

- **Amount due rounding.** The original adds the prices as Java `float`, so
  some sums carry a rounding error: `9.2 + 10.4` is returned as `19.599998`
  instead of `19.6`. The mock adds them exactly and returns `19.6`. This
  happens in 10 of the 93 non-empty zone combinations (for example `29.499998`,
  `192.29999`). The difference is below one cent.

Not reproduced, because nothing in the application depends on it: the
`405` the original returns for a `GET` on the SOAP endpoints, and the `Date`
and `Connection` response headers.
