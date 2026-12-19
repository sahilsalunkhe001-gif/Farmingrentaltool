# Farming Tools Rental — Java Full-Stack Website

A runnable starter website for renting farming equipment, built with Java 17, Spring Boot, Spring MVC, Thymeleaf, Spring Data JPA, and an embedded H2 database.

## Included
- Responsive rental website homepage with equipment photos
- Browse equipment and filter by category
- Equipment detail pages
- Rental request form with validation
- Rental requests saved to the configured database (H2 locally, PostgreSQL on Render)
- Admin pages to review rental requests and add, edit or delete equipment listings
- About and Contact pages
- CSS styling and design reference image

## Requirements
- JDK 17 or newer
- Maven 3.9+ (or Maven support in your IDE)
- Internet connection for remote equipment photos and Google Fonts

## Run in VS Code
1. Extract the ZIP.
2. Open the `framing-tools-rental` folder in VS Code.
3. Install the **Extension Pack for Java** and **Spring Boot Extension Pack**.
4. Open a terminal in the project folder.
5. Run `mvn spring-boot:run`.
6. Open http://localhost:8080.

You can also open the project in IntelliJ IDEA and run `FramingRentalApplication.java`.

## Database
The project uses an embedded H2 file database. It stores data under `./data/` and creates the schema automatically. H2 console: http://localhost:8080/h2-console
- JDBC URL: `jdbc:h2:file:./data/framingrental`
- User: `sa`
- Password: (blank)

## Deploy on Render
The repository includes a Render Blueprint (`render.yaml`) and a Dockerfile. The Blueprint creates the web service and a PostgreSQL database.

1. Push this project to a GitHub repository.
2. In Render, choose **New → Blueprint**, connect the repository, and apply `render.yaml`.
3. Wait for the web service and database to finish deploying. The admin username is `admin`; the generated admin password is available in the service's environment settings.
4. Open the service URL and sign in at `/admin/login`.

The Blueprint uses Render's free plans for a preview deployment. Free web services can sleep when idle, and Render's free PostgreSQL databases expire after 30 days. For a live site with persistent data, change the database to a paid plan before deploying; check Render's current pricing and limits.

The hosted database starts fresh and seeds the sample equipment. Local H2 bookings, user accounts, and inventory edits are not migrated.

Before putting this starter project into public production, replace its demo authentication with production-grade authentication and CSRF protections, and replace the sample contact details and rental terms.

## Important demo notes
- Equipment names, categories, daily rates and photos are sample data in `EquipmentService.java`. Replace them with real inventory and verified image URLs.
- Photos are loaded from Unsplash image URLs, so the browser needs internet access to display them.
- Admin pages require the configured admin login. Local development defaults are `admin` / `admin123`; the Render Blueprint generates a separate password.
- Equipment listings are stored in the configured database. The sample catalog is inserted once on first startup and stays deleted if the inventory is cleared.
- Booking submission stores a request only; it does not process payments, guarantee stock availability, calculate final delivery charges or send emails.
- Replace demo contact details and rental terms before publishing.

## Main folders
- `src/main/java/.../controller` — website routes and form handling
- `src/main/java/.../model` — JPA rental booking entity
- `src/main/java/.../repository` — database repository
- `src/main/java/.../service` — sample equipment catalog
- `src/main/resources/templates` — Thymeleaf HTML pages
- `src/main/resources/static/css` — website styling
