const API_URL = "http://localhost:8080/api";
console.log("HOME PAGE LOADED");

window.addEventListener("beforeunload", () => {
    console.log("HOME PAGE UNLOADING");
});

const loggedUser = JSON.parse(
    sessionStorage.getItem("loggedUser") || "null"
);

const card = document.getElementById("recommendation-card");
const poster = document.getElementById("movie-poster");
const title = document.getElementById("movie-title");
const rating = document.getElementById("movie-rating");
const meta = document.getElementById("movie-meta");
const overview = document.getElementById("movie-overview");

const message = document.getElementById("recommendation-message");

const moviesButton = document.getElementById("movies-button");
const seriesButton = document.getElementById("series-button");
const logoutButton = document.getElementById("logout-button");
const trailerButton = document.getElementById("trailer-button");
const trailerModal = document.getElementById("trailer-modal");
const trailerPlayer = document.getElementById("trailer-player");
const trailerMessage = document.getElementById("trailer-message");
const closeTrailerButton = document.getElementById("close-trailer");


let currentMedia = "movies";
let recommendations = [];
let currentIndex = 0;

let startX = 0;
let currentX = 0;
let isDragging = false;
let isAnimating = false;
let currentPage = 1;
let isLoadingMore = false;

const SWIPE_THRESHOLD = 110;

// Check logged user
if (!loggedUser || !loggedUser.id) {
    window.location.replace("login.html");
} else {
    loadRecommendations("movies");
}

// Load recommendations
async function loadRecommendations(mediaType) {

    currentMedia = mediaType;
    currentIndex = 0;
    currentPage = 1;
    recommendations = [];
    isLoadingMore = false;

    card.style.display = "none";
    message.textContent = "Loading recommendations...";
    message.className = "status-message";

    updateToggleButtons();

    try {
        const response = await fetch(
            `${API_URL}/recommendations/${mediaType}/${loggedUser.id}?page=1`
        );

        if (!response.ok) {
            throw new Error(`HTTP error: ${response.status}`);
        }

        recommendations = await response.json();

        // Se a página não tiver recomendações, tenta as próximas
        while (recommendations.length === 0 && currentPage < 500) {
            const loaded = await loadNextPage();

            if (loaded) {
                break;
            }
        }

        if (recommendations.length === 0) {
            message.textContent = "No recommendations available for now.";
            return;
        }

        showCurrentRecommendation();

    } catch (error) {
        console.error("Recommendation error:", error);

        message.textContent =
            "Could not load recommendations. Please try again.";

        message.className = "status-message error";
    }
}

// Display recommendation
async function showCurrentRecommendation() {

    isAnimating = false;

    if (currentIndex >= recommendations.length) {

        card.style.display = "none";

        const loaded = await loadNextPage();

        if (!loaded) {
            message.textContent =
                "You've seen all available recommendations!";
            return;
        }
    }

    const movie = recommendations[currentIndex];

    title.textContent = movie.title || "Untitled";

    rating.textContent = movie.voteAverage != null
        ? `★ ${Number(movie.voteAverage).toFixed(1)}`
        : "No rating";

    const year = movie.releaseDate
        ? movie.releaseDate.substring(0, 4)
        : "Year unavailable";

    meta.textContent =
        `${year} · ${currentMedia === "movies" ? "Movie" : "TV Show"}`;

    overview.textContent =
        movie.overview || "No description available.";

    if (movie.posterUrl) {
        poster.src = movie.posterUrl.startsWith("http")
            ? movie.posterUrl
            : `https://image.tmdb.org/t/p/w500${movie.posterUrl}`;
    } else {
        poster.removeAttribute("src");
    }

    poster.onerror = () => {
        poster.removeAttribute("src");
        poster.alt = "Poster unavailable";
    };

    poster.alt = `${movie.title} poster`;

    card.style.display = "block";
    card.style.transform = "translateX(0) rotate(0deg)";

    message.textContent =
        `${currentIndex + 1} of ${recommendations.length} recommendations`;
}

// Save rating to backend
async function saveRating(type) {

    const movie = recommendations[currentIndex];

    if (!movie) return;

    const ratingData = {
        userId: loggedUser.id,

        content: {
            tmdbId: movie.tmdbId,
            title: movie.title,
            overview: movie.overview,
            posterUrl: movie.posterUrl,
            releaseDate: movie.releaseDate,
            genreIds: movie.genreIds,
            voteAverage: movie.voteAverage,
            mediaType: movie.mediaType,
            recommendationScore: movie.recommendationScore
        },

        type: type
    };

    try {

        const response = await fetch(`${API_URL}/ratings`, {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(ratingData)
        });

        if (!response.ok) {
            throw new Error(`Rating failed: ${response.status}`);
        }

        console.log(`${type} saved successfully:`, movie.title);

        return true;

    } catch (error) {

        console.error("Error saving rating:", error);

        message.textContent =
            "Could not save your rating. Please try again.";

        message.className = "status-message error";

        return false;
    }
}

// Open trailer
async function openTrailer() {

    const movie = recommendations[currentIndex];

    if (!movie) return;

    trailerModal.classList.remove("hidden");
    trailerPlayer.innerHTML = "";
    trailerMessage.textContent = "Loading trailer...";

    trailerButton.disabled = true;

    const type = currentMedia === "movies" ? "MOVIE" : "SERIES";

    try {

        const response = await fetch(
            `${API_URL}/movies/tmdb/${movie.tmdbId}/trailer?type=${type}`
        );

        if (response.status === 404) {
            trailerMessage.textContent =
                "Sorry, no trailer is available for this title.";
            return;
        }

        if (!response.ok) {
            throw new Error(`HTTP error: ${response.status}`);
        }

        const videoKey = await response.text();

        if (!videoKey.trim()) {
            trailerMessage.textContent =
                "No trailer is available for this title.";
            return;
        }

        const iframe = document.createElement("iframe");

        iframe.src =
            `https://www.youtube.com/embed/${encodeURIComponent(videoKey)}?autoplay=1`;

        iframe.title = `${movie.title} trailer`;
        iframe.allow =
            "accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share";
        iframe.allowFullscreen = true;

        trailerPlayer.appendChild(iframe);

        trailerMessage.textContent = "";

    } catch (error) {

        console.error("Trailer error:", error);

        trailerMessage.textContent =
            "Could not load the trailer. Please try again.";

    } finally {

        trailerButton.disabled = false;
    }
}

// Close trailer
function closeTrailer() {

    trailerModal.classList.add("hidden");

    // Removing the iframe stops the video.
    trailerPlayer.innerHTML = "";

    trailerMessage.textContent = "";
}

trailerButton.addEventListener("click", (event) => {
    event.stopPropagation();
    openTrailer();
});

closeTrailerButton.addEventListener("click", closeTrailer);

// Close when clicking outside the player
trailerModal.addEventListener("click", (event) => {

    if (event.target === trailerModal) {
        closeTrailer();
    }
});

// Prevent the trailer button from triggering a card swipe
trailerButton.addEventListener("pointerdown", (event) => {
    event.stopPropagation();
});

// Process swipe and save rating
async function handleSwipe(action) {

    if (isAnimating || currentIndex >= recommendations.length) {
        return;
    }

    const cardPosition = card.getBoundingClientRect().top;
    isAnimating = true;

    const type = action === "like" ? "LIKE" : "DISLIKE";
    const direction = action === "like" ? 1 : -1;

    // Save to database first
    const saved = await saveRating(type);

    if (!saved) {
        isAnimating = false;
        card.style.transform = "translateX(0) rotate(0deg)";
        return;
    }

    // Animate card away
    card.style.transform =
        `translateX(${direction * 1000}px) rotate(${direction * 25}deg)`;

    setTimeout(async () => {

        currentIndex++;

        await showCurrentRecommendation();

        // Wait for the layout to update
        requestAnimationFrame(() => {

            const newCardPosition = card.getBoundingClientRect().top;

            const difference = newCardPosition - cardPosition;

            // Correct the scroll position
            window.scrollBy(0, difference);

        });

    }, 220);
}

// Mouse and touch swipe
card.addEventListener("pointerdown", (event) => {

    if (event.button !== 0 || isAnimating) return;

    startX = event.clientX;
    currentX = startX;
    isDragging = true;

    card.classList.add("swiping");
    card.setPointerCapture(event.pointerId);
});

card.addEventListener("pointermove", (event) => {

    if (!isDragging) return;

    currentX = event.clientX;

    const difference = currentX - startX;
    const rotation = difference * 0.04;

    card.style.transform =
        `translateX(${difference}px) rotate(${rotation}deg)`;
});

card.addEventListener("pointerup", () => {

    if (!isDragging) return;

    isDragging = false;
    card.classList.remove("swiping");

    const difference = currentX - startX;

    if (difference > SWIPE_THRESHOLD) {
        handleSwipe("like");
    } else if (difference < -SWIPE_THRESHOLD) {
        handleSwipe("dislike");
    } else {
        card.style.transform = "translateX(0) rotate(0deg)";
    }
});

card.addEventListener("pointercancel", () => {

    isDragging = false;
    card.classList.remove("swiping");
    card.style.transform = "translateX(0) rotate(0deg)";
});

// Keyboard controls
document.addEventListener("keydown", (event) => {

    if (
        event.key !== "ArrowRight" &&
        event.key !== "ArrowLeft"
    ) {
        return;
    }

    if (
        !trailerModal.classList.contains("hidden") ||
        card.style.display === "none" ||
        isAnimating ||
        isDragging
    ) {
        return;
    }

    if (card.style.display === "none" || isAnimating || isDragging) {
        return;
    }

    if (event.target.matches("input, textarea, select")) {
        return;
    }

    event.preventDefault();

    if (event.key === "ArrowRight") {
        handleSwipe("like");
    } else {
        handleSwipe("dislike");
    }
});

// Switch media
moviesButton.addEventListener("click", () => {

    if (currentMedia !== "movies") {
        loadRecommendations("movies");
    }
});

seriesButton.addEventListener("click", () => {

    if (currentMedia !== "series") {
        loadRecommendations("series");
    }
});

function updateToggleButtons() {

    moviesButton.classList.toggle(
        "active",
        currentMedia === "movies"
    );

    seriesButton.classList.toggle(
        "active",
        currentMedia === "series"
    );
}

// Logout
logoutButton.addEventListener("click", () => {

    sessionStorage.removeItem("loggedUser");

    window.location.replace("login.html");
});

async function loadNextPage() {

    if (isLoadingMore) return false;

    isLoadingMore = true;
    message.textContent = "Loading more recommendations...";

    try {
        const nextPage = currentPage + 1;

        const response = await fetch(
            `${API_URL}/recommendations/${currentMedia}/${loggedUser.id}?page=${nextPage}`
        );

        if (!response.ok) {
            throw new Error(`HTTP error: ${response.status}`);
        }

        const newRecommendations = await response.json();

        currentPage = nextPage;

        if (!newRecommendations || newRecommendations.length === 0) {
            return false;
        }

        recommendations = [...recommendations, ...newRecommendations];
        return true;

    } catch (error) {
        console.error("Error loading next page:", error);

        message.textContent =
            "Could not load more recommendations.";

        message.className = "status-message error";

        return false;

    } finally {
        isLoadingMore = false;
    }
}

document.addEventListener("keydown", (event) => {

    if (event.key === "Escape") {
        closeTrailer();
    }

});

window.addEventListener("beforeunload", (event) => {
    console.trace("PAGE IS RELOADING");
});