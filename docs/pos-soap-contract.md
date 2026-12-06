# POS / Inventory SOAP contract (Person A)

**Contract file:** `contracts/xsd/pos.xsd` (namespace `http://fooddelivery.com/pos`)
**The WSDL is NOT hand-written.** It is generated dynamically at runtime by Spring-WS
(`DefaultWsdl11Definition`) from the XSD. Available at: `http://soap-service:8090/ws/pos.wsdl`.
JAXB only generates the Java classes from the XSD; it plays no part in producing the WSDL.

- SOAP endpoint: `POST http://soap-service:8090/ws` (SOAP 1.1, document/literal wrapped)
- Internal only: never exposed to clients. No WS-Security (documented gap, time constraint).

## Operations

| Operation | Request | Response |
|---|---|---|
| getMenu | restaurantId | restaurant {restaurantId, name}, item* {itemId, name, priceCents} |
| checkStock | restaurantId, item+ {itemId, quantity} | available (always true; failures are Faults) |
| pushOrderToKitchen | orderId, restaurantId, item+ | accepted, estimatedPrepMinutes |

## SOAP Faults (business errors)

| Fault code (local part) | When | REST status via the adapter |
|---|---|---|
| STOCK_UNAVAILABLE | item out of stock, quantity too high, or item not on the menu | 409 |
| RESTAURANT_NOT_FOUND | unknown restaurantId | 404 |

Read the code with `SoapFaultClientException.getFaultCode().getLocalPart()`.
Order must branch on the Fault, not on a boolean.

## REST adapter (what Order calls)

Same service, port 8090. It calls the SOAP endpoint internally and converts the result to JSON.

| Method + path | Body | Success | Errors (shape `{error,message,code}`) |
|---|---|---|---|
| GET /api/v1/pos/restaurants/{id}/menu | - | 200 `{restaurantId, restaurantName, items[]}` | 404 RESTAURANT_NOT_FOUND |
| POST /api/v1/pos/stock-checks | `{restaurantId, items:[{itemId, quantity}]}` | 200 `{available:true}` | 409 STOCK_UNAVAILABLE, 404 RESTAURANT_NOT_FOUND |
| POST /api/v1/pos/kitchen-orders | `{orderId, restaurantId, items[]}` | 201 `{accepted, estimatedPrepMinutes}` | 404 RESTAURANT_NOT_FOUND |

POS unreachable or timeout: 503 `POS_SERVICE_UNAVAILABLE` (produced on Order's side by its fallback).
Typical response time of the mock: a few milliseconds, so a 3 s timeout is plenty.

## Seed data (fixed UUIDs, reusable by Catalogue)

| Restaurant | restaurantId |
|---|---|
| Pizza Monastir | 11111111-1111-1111-1111-111111111111 |
| Burger House | 22222222-2222-2222-2222-222222222222 |

| Item | itemId | priceCents | stock |
|---|---|---|---|
| Margherita | aaaaaaaa-0000-0000-0000-000000000001 | 1200 | 50 |
| Pepperoni | aaaaaaaa-0000-0000-0000-000000000002 | 1500 | 40 |
| Tiramisu | aaaaaaaa-0000-0000-0000-000000000003 | 600 | 0 (demo of STOCK_UNAVAILABLE) |
| Classic Burger | bbbbbbbb-0000-0000-0000-000000000001 | 1000 | 30 |
| Fries | bbbbbbbb-0000-0000-0000-000000000002 | 400 | 100 |

Any change to `pos.xsd` must be announced to the team immediately.