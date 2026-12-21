# Food Rescue | Project proposal



### 1. Problem & Product Vision
- **Problem**: Restaurants and cafes discard large quantities of fresh surplus food daily, while nearby families and local charities face food insecurity within the same neighborhood.
- **Target Users**: Donors (Restaurants/Cafes), Volunteers (Local Couriers), Beneficiaries (Charities/Families), and System Admins.
- **Product Vision**: A hyper-local, event-driven Java web platform that connects surplus food donors with nearby volunteers and beneficiaries in real time before food expires.

### 2. Persona
- **Name**: Khalid (Restaurant Manager, Makkah)
- **Goals**: Donate unsold fresh meals quickly at closing time without disrupting staff operations.
- **Pain Points**: Calling charities manually takes too long; food spoils before pickup is arranged.

### 3. Scenario
At 10:30 PM, Khalid has 15 fresh chicken meals remaining. He logs into the platform, posts the meal details and expiry time, and selects the "Nearest Distance" matching strategy. The system notifies up to five available volunteers ranked by distance. Al-Bir Charity Association shares its beneficiary number with Ahmed. He enters the number when accepting the order, picks up the meals and confirms delivery. Only the assigned beneficiary sees the delivery in its tracking view.

### 4. User Stories
1. **As a Donor**, I want to post surplus meals with quantity and expiry time so that nearby volunteers are alerted immediately.
2. **As a Volunteer**, I want to accept an available rescue order and update its delivery stages so that no two volunteers claim the same meal.
3. **As a Beneficiary**, I want to track incoming food deliveries in real time so that I can prepare to receive them.
4. **As an Admin**, I want to monitor platform statistics and suspend abusive accounts so that system reliability and trust are maintained.

### 5. Prioritized Features (Traceable to User Stories)
| Priority | Feature | Linked User Story |
|---|---|---|
| P1 | JWT Authentication & Role-Based Access Control (RBAC) | All |
| P1 | Meal Publishing & Automated Volunteer Notification (Observer) | US-1 |
| P1 | Strict Order State Machine with Optimistic Locking (`@Version`) | US-2 |
| P2 | Dynamic Volunteer Matching Strategies (Nearest / Rating / Workload) | US-1, US-2 |
| P2 | Real-Time SSE Status Stream | US-3 |
| P3 | Admin Analytics & Account Management | US-4 |

---

### 6. Backlog and iteration plan

The following plan maps each user story to a verifiable outcome. This plan is a backlog, not a claim of completed sprint dates. The repository was inspected on 20 December and the combined source was tested on 21 December 2026.

| Planned iteration | Priority | Backlog item | Acceptance check |
|---|---|---|---|
| 1 | P1 | Accounts and database for all roles | A restaurant can register. Public registration rejects an administrator. |
| 1 | P1 | US-1, post a meal | A valid meal creates one available order. A zero quantity returns HTTP 400. |
| 2 | P1 | US-2, reserve and deliver | The assigned driver can pick up and deliver. A second driver cannot take over. |
| 2 | P2 | US-1 and US-2, matching and notifications | Each strategy orders candidates by its stated metric and selects up to five. |
| 2 | P2 | US-3, private tracking | The selected beneficiary receives three state changes. An unrelated user receives none. |
| 3 | P3 | US-4, administration | Verify statistics and suspension with a trusted administrator. |
| 3 | P1 | Integration and acceptance | Align source paths, review the pull requests, run the full test suite and rehearse the demonstration. |


## Architecture and storage

The team can deploy one Spring Boot application and commit meal and order changes in one database transaction. Packages keep authentication, matching and delivery logic independently testable. Notifications run after the transaction commits so a rolled-back reservation cannot send a false confirmation. Notification delivery is asynchronous and an interrupted process may lose an event. Reloading the dashboard retrieves the stored order state.

```mermaid
flowchart TD
    UI["React dashboards"] -->|"REST with JWT"| API["Spring Boot controllers"]
    API --> Services["Meals and orders"]
    Services -->|"Transaction"| DB[("PostgreSQL")]
    Services -->|"After commit"| Observer["Notification observer"]
    Observer --> Match["Volunteer ranking"]
    Observer -->|"Store notification"| DB
    Observer -->|"Private SSE"| UI
```

- **Observer Pattern (`com.foodrescue.events`)**: `MealService` publishes `MealCreatedEvent`; `MealNotificationObserver` asynchronously matches volunteers and creates notifications without tight coupling.
- **Strategy Pattern (`com.foodrescue.routing`)**: `VolunteerMatchingContext` dynamically delegates ranking to `NearestDistanceStrategy`, `HighestRatingStrategy`, or `LeastOrdersTodayStrategy`.
- **State Pattern (`com.foodrescue.orders`)**: `OrderState` enforces legal transitions (`AVAILABLE -> RESERVED -> IN_DELIVERY -> DELIVERED`, or `CANCELLED`), throwing `InvalidStateTransitionException` on illegal transitions.

### 2. ER Diagram (Mermaid)
```mermaid
erDiagram
    USERS ||--o| DONOR_PROFILES : has
    USERS ||--o| VOLUNTEER_PROFILES : has
    USERS ||--o{ NOTIFICATIONS : receives
    DONOR_PROFILES ||--o{ MEALS : posts
    MEALS ||--|| RESCUE_ORDERS : creates
    VOLUNTEER_PROFILES |o--o{ RESCUE_ORDERS : delivers
    USERS |o--o{ RESCUE_ORDERS : receives_as_beneficiary
```

The schema creates six tables. Each order references exactly one meal through a unique foreign key. The volunteer and beneficiary remain optional until a volunteer reserves the meal. A version column supports optimistic locking during competing updates. See [schema.sql](../database/schema.sql).


## Roles
- أحمد — Auth, registration, admin and Maven
- عصام حامد السلمي — Meals, photos and order states
- سلمان — Ranking, notifications and SSE
- عدنان — PostgreSQL and automated tests
- بندر فيصل الحربي — React, documentation and Compose
