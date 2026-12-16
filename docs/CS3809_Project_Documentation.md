# CS3809 Project Documentation: Hyper-Local Food Rescue & Redistribution Platform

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
At 10:30 PM, Khalid has 15 fresh chicken meals remaining. He logs into the platform, posts the meal details and expiry time, and selects the "Nearest Distance" matching strategy. The system immediately notifies the 5 closest available volunteers. Volunteer Ahmed accepts the order within 2 minutes, picks up the meals, and delivers them to Al-Bir Charity Association while the beneficiary tracks the live status.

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

## Phase 2: Architecture, Design, Security & Testing

### 1. Modular Monolith & Design Patterns
- **Observer Pattern (`com.foodrescue.events`)**: `MealService` publishes `MealCreatedEvent`; `MealNotificationObserver` asynchronously matches volunteers and creates notifications without tight coupling.
- **Strategy Pattern (`com.foodrescue.routing`)**: `VolunteerMatchingContext` dynamically delegates ranking to `NearestDistanceStrategy`, `HighestRatingStrategy`, or `LeastOrdersTodayStrategy`.
- **State Pattern (`com.foodrescue.orders.state`)**: `OrderState` enforces legal transitions (`AVAILABLE -> RESERVED -> IN_DELIVERY -> DELIVERED`, or `CANCELLED`), throwing `InvalidStateTransitionException` on illegal transitions.

### 2. ER Diagram (Mermaid)
```mermaid
erDiagram
    USERS ||--o| DONOR_PROFILES : has
    USERS ||--o| VOLUNTEER_PROFILES : has
    USERS ||--o{ NOTIFICATIONS : receives
    DONOR_PROFILES ||--o{ MEALS : posts
    MEALS ||--|| RESCUE_ORDERS : creates
    VOLUNTEER_PROFILES ||--o{ RESCUE_ORDERS : delivers
    USERS ||--o{ RESCUE_ORDERS : receives_as_beneficiary
```

### 3. Security & Privacy Controls
- Stateless JWT authentication (`JwtAuthenticationFilter`) with BCrypt password hashing.
- Method-level RBAC (`@PreAuthorize("hasRole('DONOR')")`, `hasRole('VOLUNTEER')`, `hasRole('ADMIN')`).
- Input validation via Jakarta Bean Validation (`@NotBlank`, `@Min`, `@Future`, `@Email`) and centralized `@RestControllerAdvice` error responses.

### 4. Testing Evidence
- `OrderStateMachineTest`: Verifies valid lifecycle transitions and rejection of double-booking or post-delivery cancellation.
- `VolunteerMatchingStrategyTest`: Verifies ranking behavior across all 3 concrete strategies.
- `MealObserverTest`: Verifies decoupled notification dispatch using Mockito.
- `MealValidationIntegrationTest`: Verifies HTTP 400 Bad Request on invalid meal inputs via MockMvc + H2.

### 5. Team Contribution Table (Template)
| Student | Role | Assigned Modules | GitHub Branch / PRs |
|---|---|---|---|
| Student 1 | Team Lead & Auth/Admin | `auth`, `admin`, SecurityConfig | `feature/auth-admin` |
| Student 2 | Core Domain & Patterns | `meals`, `orders` (State Machine), `events` | `feature/meals-state-machine` |
| Student 3 | Geo-Routing & Notifications | `routing` (Strategy), `notifications`, SSE | `feature/routing-notifications` |
| Student 4 | Database & Testing | `database/schema.sql`, JUnit/MockMvc tests | `feature/db-tests` |
| Student 5 | Frontend & Docs | React Dashboards, `docs/`, Docker | `feature/frontend-ui` |
