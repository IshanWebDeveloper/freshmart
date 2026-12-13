# FreshMart Grocery Delivery System

CI6115 Programming III, Coursework 2. Student K2635743.

A console application in plain Java 21 (no frameworks) for a grocery delivery service. It applies five design patterns:

| Pattern | Package | Classes |
|---|---|---|
| Builder | `com.freshmart.order` | `K2635743_OrderBuilder` |
| State | `com.freshmart.state` | `K2635743_OrderState`, `K2635743_PlacedState`, `K2635743_OutForDeliveryState`, `K2635743_DeliveredState`, `K2635743_CancelledState` |
| Observer | `com.freshmart.observer` | `K2635743_OrderStatusObserver`, `K2635743_CustomerNotificationObserver`, `K2635743_AuditLogObserver` (the subject is `K2635743_DeliveryOrder`) |
| Strategy | `com.freshmart.pricing` | `K2635743_PricingStrategy` plus one class per category, and `K2635743_PricingStrategyRegistry` |
| Decorator | `com.freshmart.billing` | `K2635743_BillComponent`, `K2635743_ProductTotalBill`, `K2635743_BillDecorator`, `K2635743_DiscountDecorator`, `K2635743_DeliveryFeeDecorator`, `K2635743_TaxDecorator` |

## Build, test and run

```
mvn package
java -jar target/freshmart-1.0.jar
```

To run as if it were a given date and time (useful for demonstrating the no-same-day-delivery rule):

```
java -Dfreshmart.now=2026-12-02T10:00 -jar target/freshmart-1.0.jar
```

Type `b` at any prompt to go back to the menu.

## Demo data

- Administrator login: `admin` / `admin123`.
- Customers: NIC `200012345678` (Nimal Perera, with an order in each status) and `912345678V` (Kumari Silva).
- Products: every category has In Stock items, plus Low Stock (`VEG-004`, `FRU-003`, `HOU-004`) and Out of Stock (`VEG-005`, `DAI-004`) items.
