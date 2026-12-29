# Movie Explorer

Full-stack Movie Explorer web application built with **Spring Boot**, **MySQL**, **Spring Security (JWT)**, and **React (Vite)**, integrating live movie data from the **TMDB API**.

## Features

- **Movie Discovery:** Browse Trending, Popular, and Top Rated movies with pagination.
- **Search & Genre Filtering:** Search movies by title or discover movies by TMDB genre.
- **Movie Details & Trailers:** View overview, runtime, release date, genres, top cast, and embedded YouTube trailers.
- **Side-by-Side Movie Comparator:** Compare any two movies on TMDB rating, community review average, runtime difference, shared genres, shared cast, and computed DNA compatibility score.
- **User Authentication:** Stateless JWT authentication with BCrypt password hashing (`/api/auth/register`, `/api/auth/login`).
- **Personal Watchlist (MySQL):** Save movies, filter by watched / want-to-watch, toggle watched status, and remove items.
- **Community Reviews (MySQL):** Rate movies (1–10) and write, update, or delete your own reviews.
- **Response Caching & Validation:** Spring Cache on TMDB catalog/detail endpoints, Jakarta Bean Validation, and global REST error handling.

## Tech Stack

- **Backend:** Java 17, Spring Boot 4, Spring Web MVC, Spring Security, Spring Data JPA, Spring Cache, Bean Validation, Jackson, Maven
- **Database:** MySQL 8+
- **Frontend:** React 19, Vite, CSS3

## Database Setup

Run the standalone SQL schema script in MySQL before starting the application:

```sql
SOURCE sql/movie_explorer.sql;
```

This creates the `movie_explorer` database and the `users`, `watchlist`, and `movie_reviews` tables.

## Environment Variables

Configure these variables in your shell or IDE run configuration:

| Variable | Description | Default |
| --- | --- | --- |
| `TMDB_API_KEY` | Your TMDB v3 API key (required for movie endpoints) | — |
| `DB_URL` | MySQL JDBC URL | `jdbc:mysql://localhost:3306/movie_explorer` |
| `DB_USERNAME` | MySQL username | `root` |
| `DB_PASSWORD` | MySQL password (required) | — |
| `JWT_SECRET` | Secret key for HMAC-SHA256 JWT signing | dev default |

## Running Locally

### 1. Start the Backend (Port 8080)

```bash
cd move-explorer
./mvnw spring-boot:run
```

### 2. Start the Frontend (Port 5173)

```bash
cd move-explorer/movie-explorer-web
npm install
npm run dev
```

Vite proxies `/api/*` requests directly to `http://localhost:8080`.

## API Endpoints

### Movies (Public)
- `GET /api/movies/trending?page=1`
- `GET /api/movies/popular?page=1`
- `GET /api/movies/top-rated?page=1`
- `GET /api/movies/search?query=inception&page=1`
- `GET /api/movies/genres`
- `GET /api/movies/discover?genreId=28&page=1`
- `GET /api/movies/compare?firstId=27205&secondId=157336`
- `GET /api/movies/{id}`

### Authentication
- `POST /api/auth/register`
- `POST /api/auth/login`
- `GET /api/auth/me` *(Authenticated)*

### Watchlist *(Authenticated)*
- `GET /api/watchlist`
- `GET /api/watchlist/check/{tmdbId}`
- `POST /api/watchlist`
- `PATCH /api/watchlist/{tmdbId}?watched=true`
- `DELETE /api/watchlist/{tmdbId}`

### Reviews
- `GET /api/reviews/movie/{tmdbId}` *(Public)*
- `GET /api/reviews/my` *(Authenticated)*
- `POST /api/reviews` *(Authenticated)*
- `DELETE /api/reviews/{id}` *(Authenticated)*
