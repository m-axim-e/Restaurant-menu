# Restaurant Self-Ordering System

Modules: `:shared` (DTOs, enums, paths) · `:server` (Spring Boot + SQLite) · `:table-client` (JavaFX) · `:kitchen-client` (JavaFX)

Requires JDK 17 or newer.

## Run (each in its own terminal, server first)

    ./gradlew :server:bootRun          # http://localhost:8080  (alias: :server:run)
    ./gradlew :table-client:run
    ./gradlew :kitchen-client:run

Build everything: `./gradlew clean build`

If you change an entity and get schema errors, delete `server/restaurant.db` and restart.

## REST API (menu - Member 1)

| Method | Path | Body | Result |
|---|---|---|---|
| GET | /api/menu[?categoryId=] | - | List<MenuItemDTO> (sold-out items included, available=false) |
| GET | /api/menu/{id} | - | MenuItemDTO |
| GET | /api/menu/categories | - | List<CategoryDTO> |
| POST | /api/menu/categories | CategoryDTO | 201 CategoryDTO |
| POST | /api/menu | MenuItemDTO | 201 MenuItemDTO |
| PUT | /api/menu/{id} | MenuItemDTO | MenuItemDTO |
| DELETE | /api/menu/{id} | - | 204 |
| PATCH | /api/menu/{id}/availability | `{"available": false}` | MenuItemDTO |

Images are served at `http://localhost:8080` + `imageUrl` (e.g. `/images/ribeye.png`).

## Shared contract (do not change without telling the team)

- `ApiPaths` / `Topics` hold every URL and topic name. STOMP endpoint: `/ws`.
- Topics: `/topic/kitchen-orders` (OrderDTO), `/topic/table-{n}` (OrderDTO), `/topic/menu-updates` (MenuItemDTO).
- `OrderStatus`: PENDING -> PREPARING -> READY -> COMPLETED.
- JavaFX clients should use `Json.mapper()` / `Json.readList(...)` from `:shared`.

## Hook for real-time menu updates (Member 2)

`MenuService` publishes a `MenuItemChangedEvent` whenever availability or an item changes:

    @Component
    class MenuBroadcaster {
        private final SimpMessagingTemplate template;
        MenuBroadcaster(SimpMessagingTemplate template) { this.template = template; }

        @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
        void onMenuChanged(MenuItemChangedEvent e) {
            template.convertAndSend(Topics.MENU_UPDATES, e.item());
        }
    }
