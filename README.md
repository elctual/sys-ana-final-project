# MovieCritics

A desktop movie library for families, built in Java Swing on top of MySQL. Parents curate the collection and decide what children can see; everyone can rate, comment on and track the movies they watch.

Built by **Elif Andibay** and **Arda Turgut** as the final project of *SE 2232 Software System Analysis* at Yaşar University (Spring 2026), together with a full IEEE 830 requirements specification and UML models.

<p align="center">
  <img src="docs/screenshots/parent-main-window.png" alt="Parent view of MovieCritics" width="720">
</p>

## Features

**Two roles, decided at login**

| Parent / adult (Type 1) | Child (Type 2) |
| --- | --- |
| Add, edit and delete movies | Browse movies that are not age-restricted |
| Mark movies as parentally restricted | Mark movies as watched or unwatched |
| Create, edit and delete family accounts, reset passwords | Rate movies (0–10) and leave comments |
| Remove comments | Keep a personal watchlist |
| See family analytics: watched movies, ratings, watchlist size per user | Track progress and see the family's ratings |

Both roles can search by title or director, filter by year and genre, and open a detail view for each movie (director, leading and supporting actors, description).

<p align="center">
  <img src="docs/screenshots/child-main-window.png" alt="Child view: restricted titles are hidden" width="49%">
  <img src="docs/screenshots/manage-users.png" alt="Manage users dialog" width="49%">
</p>

## Architecture

The app follows **Model–View–Controller** with a **DAO** layer between the controllers and the database:

```
View (Swing frames and dialogs)
   │  user actions
   ▼
Controller (Login, Movie, User, Watchlist, Analytics)
   │
   ▼
Model: DAOs (MovieDAO, UserDAO, PersonDAO, WatchlistDAO) + entities (Movie, User, Person, Watchlist)
   │  JDBC, prepared statements
   ▼
MySQL  ◄── DatabaseManager (Singleton connection)
```

- All SQL goes through `PreparedStatement`s, including the dynamic search query built from `MovieFilter`.
- `DatabaseManager` is a Singleton that reads its connection settings from `db.properties` or environment variables, so no credentials live in the code.
- Two main windows (`Type1MainFrame`, `Type2MainFrame`) give each role its own interface on top of the same controllers.

```
sys-ana/src/main/java/
├── Controller/   AnalyticsController, LoginController, MovieController, UserController, WatchlistController
├── Model/        DAOs, entities, MovieFilter, DatabaseManager
├── View/         LoginFrame, Type1MainFrame, Type2MainFrame and dialogs
└── com/mycompany/sys/ana/SysAna.java   (entry point)
```

## Analysis and design documents

The [`docs`](docs) folder holds the analysis work behind the code:

- [Software Requirements Specification](docs/SRS_MovieCritics.docx) (IEEE 830): functional and non-functional requirements, actors, scenarios and use case forms
- [Use case diagram](docs/diagrams/use-case-diagram.jpg) and [class diagram](docs/diagrams/class-diagram.jpg)
- Sequence diagrams for [adding a movie](docs/diagrams/sequence-add-movie.jpg), [adding to a watchlist](docs/diagrams/sequence-add-to-watchlist.jpg) and [search and filter](docs/diagrams/sequence-search-and-filter.jpg)
- [Context diagram](docs/diagrams/context-diagram.jpg) and [level 0 DFD](docs/diagrams/level-0-dfd.jpg)
- The Visual Paradigm project with all models: [`Diagrams.vpp`](docs/diagrams/Diagrams.vpp)

<p align="center">
  <img src="docs/diagrams/use-case-diagram.jpg" alt="Use case diagram" width="720">
</p>

## Getting started

**Requirements:** JDK 17 or newer, Maven, MySQL 8.

1. Create the database and sample data:
   ```bash
   mysql -u root -p < database/schema_and_seed.sql
   ```
2. Configure the connection. Copy `sys-ana/db.properties.example` to `sys-ana/db.properties` and fill in your MySQL user and password. Alternatively, set `MOVIECRITICS_DB_URL`, `MOVIECRITICS_DB_USER` and `MOVIECRITICS_DB_PASSWORD`.
3. Run the app from the `sys-ana` folder:
   ```bash
   cd sys-ana
   mvn compile exec:java
   ```
   Or open `sys-ana` in NetBeans or IntelliJ and run `SysAna`.

**Sample accounts** (from the seed data):

| Username | Password | Role |
| --- | --- | --- |
| parent1 | pass123 | Parent |
| child1 | child111 | Child |

## Tests

`DatabaseManagerTest` (JUnit 5) checks the Singleton and the connection lifecycle, and `MovieDAOTest` checks that parental restrictions are saved and that search matches titles and directors. The database tests run against a local MySQL and are skipped when none is configured:

```bash
cd sys-ana
mvn test
```

## Known limitations

- Passwords are stored in plain text in the sample schema; a real deployment would hash them (for example with bcrypt).
- Ratings, comments and the watched flag are shared by the whole family rather than stored per user.
- Posters are stored as a path or URL string; the UI does not render images yet.

## Tech stack

Java 17+ · Swing · MySQL 8 · JDBC · Maven · JUnit 5 · NetBeans · Visual Paradigm

## Authors

- **Elif Andibay**: [github.com/elctual](https://github.com/elctual)
- **Arda Turgut**
