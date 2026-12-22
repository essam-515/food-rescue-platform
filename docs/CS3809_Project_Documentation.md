# CS3809 Project Documentation: Hyper-Local Food Rescue & Redistribution Platform

[Team repository](https://github.com/essam-515/food-rescue-platform) · [Integration branch](https://github.com/essam-515/food-rescue-platform/tree/develop)

## Phase 1: Proposal & Requirements Derivation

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

## Phase 2: Architecture, Design, Security & Testing

### 1. Modular Monolith & Design Patterns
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

### 3. Access control and API design

Spring Security verifies the JWT and checks the current account status and role. BCrypt protects stored passwords. Public registration accepts donors, volunteers and beneficiaries. The database owner provisions administrator access. API responses omit password hashes and nested user records. A real-time subscription requires a signed-in account. A status event goes to the assigned beneficiary, the donor and the volunteer.

| Method and path | Caller and effect |
|---|---|
| `POST /api/auth/register` | Creates a permitted account and returns its user ID and token. Public admin registration returns 403. |
| `POST /api/meals` | A donor supplies title, description, quantity and future expiry. Invalid input returns 400. |
| `GET /api/orders/available` | Volunteers and administrators can list open orders. |
| `POST /api/orders/{id}/accept?beneficiaryId={number}` | A volunteer must identify an active beneficiary. An invalid or missing ID returns 400. |
| `POST /api/orders/{id}/pickup` and `/deliver` | Only the assigned volunteer advances the delivery. |
| `POST /api/orders/{id}/cancel` | A participant or administrator can cancel if the current state permits it. |
| `GET /api/orders` | Donors see orders for their meals, volunteers see their deliveries and beneficiaries see assigned orders. Administrators see the complete list. |
| `GET /api/stream/events` | The authenticated stream sends matched meal notifications and participant-specific delivery updates. |
| POST /api/auth/login | Returns a signed token, user ID, role and full name. |
| POST /api/meals/images | Donors upload JPG or PNG files up to 5 MB and 12 megapixels. Authenticated GET retrieves the converted PNG by ID. |
| GET /api/meals/mine | Returns the donor's meals. |
| GET /api/orders/my-deliveries | Lists deliveries for the current volunteer. |
| GET /api/notifications | Lists notifications for the signed-in account. |
| GET /api/admin/stats and /users under /api/admin | Administrators see counts and manage accounts. |
| PATCH /api/admin/users/{id}/toggle-active | Only an administrator may suspend or reactivate a non-admin account. |

The unit of rescue is one whole donation of one or more portions. Its quantity stays at the original count. Accepting a fresh meal marks it CLAIMED and the order RESERVED. A participant may cancel before pickup. Expired meals are excluded from available lists.

### 4. Test evidence

The combined copy passed ten JUnit tests. The frontend build transformed 38 modules. A separate HTTP run on an isolated PostgreSQL 18 database submitted two concurrent reservations for a single order. One returned 200 and the other returned 409. The database stored one delivered order with its beneficiary and one notification. The three monitored sessions received 4, 3 and 0 events respectively. See [captured results](test-results.txt) and [the automated workflow](../tests/workflow.mjs).

| Test | Passed | Evidence |
|---|---|---|
| FoodrescueApplicationTests | 1 | Spring starts with H2. |
| MealObserverTest | 1 | A matched volunteer receives a stored notification and a targeted event. |
| VolunteerMatchingStrategyTest | 1 | All three ranking rules select the expected first candidate. |
| OrderStateMachineTest | 3 | Valid transitions, duplicate reservations, late cancellations and premature delivery. |
| MealValidationIntegrationTest | 1 | Invalid meal input returns 400. |
| OrderAccessIntegrationTest | 3 | Restricted admin creation, private streams, account isolation and assigned delivery. |

The browser stores the session locally. Log out on shared devices. The service checks account status for each authenticated request. Use TLS, environment secrets and persistent storage for photos. The pilot requires a reset policy for daily counters across multiple days. The local test used direct Java compilation and cached libraries. Confirm Maven, Compose and the interactive presentation on the merged branch.

### 5. Team responsibilities

| Member | Account | Scope | Repository evidence before this update |
|---|---|---|---|
| أحمد | [ahmedalharbi084-star](https://github.com/ahmedalharbi084-star) | Auth, registration, admin and Maven | [PR 2](https://github.com/essam-515/food-rescue-platform/pull/2) open |
| عصام حامد السلمي | [essam-515](https://github.com/essam-515) | Meals, photos and order states | [PR 1](https://github.com/essam-515/food-rescue-platform/pull/1) merged into develop |
| سلمان | [salman-alsubhi](https://github.com/salman-alsubhi) | Ranking, notifications and SSE | [Published branch](https://github.com/essam-515/food-rescue-platform/tree/feature/matching-notifications) |
| عدنان | [AdnanAlharbi](https://github.com/AdnanAlharbi) | PostgreSQL and automated tests | Local SQL and tests. No published branch observed. |
| بندر فيصل الحربي | [bnd14](https://github.com/bnd14) | React, documentation and Compose | [PR 3](https://github.com/essam-515/food-rescue-platform/pull/3) open |

Assignments describe responsibility. Add the real review and merge links to [the review record](REVIEW.md) as team members complete their work.

### 6. Deployment and credits

[Setup instructions](../README.md) cover an empty database, the Java service, the React client and deployment. Spring Boot, Spring Security, Hibernate, JJWT, PostgreSQL, React, Vite, JUnit, Mockito and H2 are recorded in the dependency files. The Maven wrapper scripts retain their upstream notices. This integration reuses the team's original branches and corrected local version. Each student must check and explain the work they submit.
