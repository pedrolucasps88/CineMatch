# CineMatch 🎬

**Discover what to watch. Find what you love.**

CineMatch is a web application designed to make movie and TV show discovery easier, more interactive, and personalized.

Users can create an account, select their favorite genres, explore personalized recommendations, evaluate titles through a swipe-based interface, and organize movies and TV shows in a personal watchlist.

The project combines a Java backend, a web frontend, SQLite persistence, and the TMDB API to provide an interactive content discovery experience.

---

## 📌 Table of Contents

- [Project Overview](#-project-overview)
- [Core Features](#-core-features)
- [Recommendation System](#-recommendation-system)
- [Architecture](#-architecture)
- [Technology Stack](#-technology-stack)
- [TMDB Attribution](#-tmdb-attribution)
- [Getting Started](#-getting-started)
- [Project Structure](#-project-structure)
- [Project Status](#-project-status)

---

## 🎯 Project Overview

Choosing something to watch can become surprisingly difficult when there are thousands of movies and TV shows available.

CineMatch addresses this problem through three main concepts:

- **Discovery:** Explore movies and TV shows through an interactive interface.
- **Personalization:** Receive recommendations based on individual genre preferences and previous evaluations.
- **Organization:** Save interesting titles and manage a personal watchlist.

The application was developed as a Minimum Viable Product (MVP), focusing on the individual user experience.

---

## ✨ Core Features

| Feature | Description |
|---|---|
| User Registration | Create a personal account. |
| User Login | Access an existing account. |
| User Profile | View and manage profile information. |
| Genre Preferences | Select favorite genres and configure preference weights. |
| Movie Discovery | Explore personalized movie recommendations. |
| TV Show Discovery | Explore personalized TV show recommendations. |
| Interactive Evaluation | Swipe right to LIKE or left to DISLIKE a title. |
| Personalized Recommendations | Receive recommendations based on genre preferences and content ratings. |
| Personal Watchlist | Automatically save liked titles and manage the watchlist. |
| Watched Status | Mark titles as watched or not watched. |
| Trailer Integration | Watch available trailers directly through the application. |
| Data Persistence | Store users, preferences, evaluations, and watchlist information in SQLite. |

### Recommendation System

CineMatch uses a score-based recommendation mechanism rather than machine learning.

The system considers the user's genre preferences and the ratings provided by TMDB to calculate a recommendation score.

User preference weights influence how strongly each genre contributes to the recommendation score. The system also considers the content's TMDB rating when ranking available titles.

Titles already evaluated by the user are excluded from future recommendations.

---

## 🏗️ Architecture

CineMatch follows a client-server architecture, using the MVC pattern and a layered backend structure.

The frontend and backend are maintained separately within a single Git repository (monorepo).

### Backend Layers

| Layer | Responsibility |
|---|---|
| Controller | Handle HTTP requests and return responses. |
| Service | Implement business rules and application operations. |
| Repository | Manage database communication. |
| Model / Entity | Represent application domain objects and persistent data. |
| DTO | Transfer data between application layers and API requests/responses. |

The frontend communicates with the backend through HTTP requests and JSON responses.

The backend is responsible for business logic, persistence, user operations, recommendation calculations, and communication with the TMDB API.

---

## 🛠️ Technology Stack

### Backend

- **Java 25** — Main programming language.
- **Spring Boot 4.1.2** — Backend application framework.
- **Spring Web** — REST API development.
- **Spring Data JPA / Hibernate** — Database persistence and object-relational mapping.
- **Maven** — Dependency management and build automation.
- **SQLite** — Relational database.

### Frontend

- **HTML5** — Application structure.
- **CSS3** — Styling and responsive layouts.
- **JavaScript** — Application behavior and backend communication.

### External Services

- **TMDB API** — Movie and TV show information, including posters, descriptions, genres, ratings, and trailers.

### Development Tools

- **Git** — Version control.
- **GitHub** — Source code hosting.
- **Visual Studio Code** — Development environment.
- **Live Server** — Local frontend development server.
- **JUnit** — Testing.

---

## 🎬 TMDB Attribution

This product uses the TMDB API but is not endorsed or certified by TMDB.

Movie and TV show data is provided by [The Movie Database (TMDB)](https://www.themoviedb.org/).

---

## ⚙️ Getting Started

Follow these instructions to download, configure, and run CineMatch locally.

### Prerequisites

Before running the project, make sure you have:

- Java Development Kit (JDK) 25.
- Git.
- Visual Studio Code or another code editor.
- A browser such as Google Chrome.
- A TMDB account and API Read Access Token.

Maven is managed through the project's Maven Wrapper, so a separate Maven installation is not required.

### 1. Clone the Repository

Open a terminal and clone the repository:

```bash
git clone <REPOSITORY_URL>
```

Navigate to the project directory:

```bash
cd CineMatch
```

### 2. Create a TMDB Account and Obtain an API Token

CineMatch uses the TMDB API to retrieve movie and TV show information.

You must create a TMDB account and request API access before running the application.

1. Visit [The Movie Database](https://www.themoviedb.org/).
2. Create an account or sign in.
3. Open your account settings.
4. Navigate to the API section.
5. Request API access and complete the required application information.
6. After approval, open the API settings.
7. Copy your **API Read Access Token**.

The Read Access Token is required by the CineMatch backend to communicate with TMDB.

Keep this token private. Do not publish it on GitHub or expose it in frontend JavaScript files.

### 3. Configure the TMDB Token

The backend expects the following environment variable:

```text
TMDB_READ_ACCESS_TOKEN
```

You can configure it using either of the following methods.

#### Option A — Environment Variable (Recommended)

On Windows PowerShell, run:

```powershell
$env:TMDB_READ_ACCESS_TOKEN="YOUR_TMDB_READ_ACCESS_TOKEN"
```

Then, in the same terminal, start the backend.

This configuration applies to the current terminal session.

On Linux or macOS:

```bash
export TMDB_READ_ACCESS_TOKEN="YOUR_TMDB_READ_ACCESS_TOKEN"
```

#### Option B — application.properties

Alternatively, you can configure the token locally in:

```text
cinematch-backend/src/main/resources/application.properties
```

Find the TMDB token configuration and insert your token there, following the existing property name and format.

**Important:** If you use this method, do not commit the modified `application.properties` file if it contains your private token. Keep your credentials out of version control.

### 4. Run the Backend

Open a terminal and navigate to the backend directory:

```bash
cd cinematch-backend
```

On Windows:

```powershell
mvnw.cmd -Dspring-boot.run.workingDirectory=.. spring-boot:run
```

On Linux or macOS:

```bash
./mvnw -Dspring-boot.run.workingDirectory=.. spring-boot:run
```

The backend will start at:

```text
http://localhost:8080
```

Keep this terminal running while using CineMatch.

The SQLite database is configured locally and will be created or updated by the application when it starts.

### 5. Run the Frontend

Open the project in Visual Studio Code.

Navigate to the frontend directory:

```text
cinematch-frontend
```

Install or enable the **Live Server** extension if it is not already available.

Locate the frontend entry point:

```text
cinematch-frontend/index.html
```

Right-click the file and select:

**Open with Live Server**

The browser will open the application through a local address, usually:

```text
http://127.0.0.1:5500/cinematch-frontend/index.html
```

Keep the frontend server running while using the application.

Do not open the HTML file directly through the `file://` protocol.

### 6. Use CineMatch

Once both the backend and frontend are running:

1. Open the application through the frontend entry point.
2. Create a new account.
3. Select your preferred genres and configure your interests.
4. Explore personalized movie or TV show recommendations.
5. Swipe right to LIKE a title or left to DISLIKE it.
6. Access your watchlist to manage saved titles.
7. Visit your profile to view your account information.

---

## 📁 Project Structure

```text
CineMatch/
│
├── cinematch-backend/
│   ├── src/
│   │   └── main/
│   │       ├── java/
│   │       └── resources/
│   │           └── application.properties
│   ├── data/
│   ├── mvnw
│   ├── mvnw.cmd
│   └── pom.xml
│
├── cinematch-frontend/
│   ├── assets/
│   ├── css/
│   ├── js/
│   ├── pages/
│   └── index.html
│
├── .gitignore
└── README.md
```

---

## 📊 Project Status

The CineMatch MVP includes the main individual-user discovery experience.

Implemented functionality includes:

- User registration and login.
- User profile management.
- Genre preference configuration.
- TMDB integration for movies and TV shows.
- Personalized recommendation scoring.
- LIKE and DISLIKE evaluation system.
- Automatic watchlist integration for liked titles.
- Watchlist management and watched status.
- Movie and TV show trailers.
- SQLite data persistence.
- Frontend and backend integration.

Future improvements may include automated testing, interface refinements, group discovery, shared watchlists, and more advanced recommendation techniques.

---

**CineMatch** — Making the next movie night easier to decide.
