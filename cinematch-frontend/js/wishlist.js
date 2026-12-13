
const API_URL = "http://localhost:8080/api";

const loggedUser = JSON.parse(
    sessionStorage.getItem("loggedUser") || "null"
);

const wishlistGrid = document.getElementById("wishlist-grid");
const message = document.getElementById("wishlist-message");

const logoutButton = document.getElementById("logout-button");

const modal = document.getElementById("movie-modal");
const closeModalButton = document.getElementById("close-modal");

const statusFilter = document.getElementById("status-filter");
const typeFilter = document.getElementById("type-filter");

const detailTrailerButton = document.getElementById("detail-trailer-button");

const trailerModal = document.getElementById("trailer-modal");
const trailerPlayer = document.getElementById("trailer-player");
const trailerMessage = document.getElementById("trailer-message");
const closeTrailerButton = document.getElementById("close-trailer");

let wishlistItems = [];
let selectedMovie = null;

// CHECK LOGIN

if (!loggedUser || !loggedUser.id) {
    window.location.href = "../pages/login.html";
}

// LOGOUT

logoutButton.addEventListener("click", () => {
    sessionStorage.removeItem("loggedUser");
    window.location.href = "../index.html";
});

// LOAD WISHLIST

async function loadWishlist() {

    message.textContent = "Loading your wishlist...";
    message.className = "status-message";

    try {

        const response = await fetch(
            `${API_URL}/watchlist/${loggedUser.id}`
        );

        if (!response.ok) {
            throw new Error("Could not load wishlist.");
        }

        wishlistItems = await response.json();

        renderWishlist();

    } catch (error) {

        console.error("Wishlist error:", error);

        message.textContent = "Could not load your wishlist.";
        message.className = "status-message error";
    }
}

// RENDER WISHLIST

function renderWishlist() {
    wishlistGrid.innerHTML = "";

    let filteredItems = wishlistItems;

    // FILTER BY WATCHED STATUS
    if (statusFilter.value === "watched") {
        filteredItems = filteredItems.filter(item => item.watched);
    } else if (statusFilter.value === "not-watched") {
        filteredItems = filteredItems.filter(item => !item.watched);
    }

    // FILTER BY CONTENT TYPE
    if (typeFilter.value !== "all") {
        filteredItems = filteredItems.filter(item =>
            item.type === typeFilter.value
        );
    }

    if (filteredItems.length === 0) {
        message.textContent = wishlistItems.length === 0
            ? "Your wishlist is empty."
            : "No content found with these filters.";
        return;
    }

    message.textContent = "";

    filteredItems.forEach(item => {

        const card = document.createElement("article");
        card.className = "wishlist-card";

        const statusClass = item.watched
            ? "watched"
            : "not-watched";

        const statusText = item.watched
            ? "Watched"
            : "Not watched";

        const date = item.addedAt
            ? new Date(item.addedAt).toLocaleDateString()
            : "Date unavailable";

        card.innerHTML = `
    <div class="wishlist-card-content"
         data-action="details"
         data-id="${item.movieId}">

        ${item.posterUrl ? `
            <img class="wishlist-poster"
                 src="${escapeHTML(item.posterUrl)}"
                 alt="${escapeHTML(item.movieTitle)}">
        ` : ""}

        <h2>${escapeHTML(item.movieTitle)}</h2>
        <p class="wishlist-date">Added on ${date}</p>
        <span class="wishlist-status ${statusClass}">${statusText}</span>
    </div>

    <div class="wishlist-actions">
        <button class="wishlist-action-button"
            data-action="watched" data-id="${item.movieId}"
            ${item.watched ? "disabled" : ""}>
            ${item.watched ? "Already watched" : "Mark as watched"}
        </button>

        <button class="wishlist-action-button remove-button"
            data-action="remove" data-id="${item.movieId}">
            Remove from wishlist
        </button>
    </div>`;

        wishlistGrid.appendChild(card);
    });
}

// ESCAPE HTML CONTENT

function escapeHTML(value) {

    return String(value ?? "").replace(/[&<>"']/g, character => ({
        "&": "&amp;",
        "<": "&lt;",
        ">": "&gt;",
        '"': "&quot;",
        "'": "&#039;"
    })[character]);
}

// CARD ACTIONS

wishlistGrid.addEventListener("click", async (event) => {

    const button = event.target.closest("[data-action]");

    if (!button) {
        return;
    }

    const action = button.dataset.action;
    const movieId = button.dataset.id;

    if (action === "details") {
        await showMovieDetails(movieId);
    }

    if (action === "watched") {
        await markAsWatched(movieId);
    }

    if (action === "remove") {
        await removeFromWishlist(movieId);
    }
});

// MARK AS WATCHED

async function markAsWatched(movieId) {

    try {

        const response = await fetch(
            `${API_URL}/watchlist/${loggedUser.id}/${movieId}/watched`,
            {
                method: "PUT"
            }
        );

        if (!response.ok) {
            throw new Error("Could not update watched status.");
        }

        const item = wishlistItems.find(
            item => item.movieId == movieId
        );

        if (item) {
            item.watched = true;
        }

        renderWishlist();

    } catch (error) {

        console.error("Watched error:", error);
        alert("Could not mark this content as watched.");
    }
}

// REMOVE FROM WISHLIST

async function removeFromWishlist(movieId) {

    const confirmed = confirm(
        "Are you sure you want to remove this content from your wishlist?"
    );

    if (!confirmed) {
        return;
    }

    try {

        const response = await fetch(
            `${API_URL}/watchlist/${loggedUser.id}/${movieId}`,
            {
                method: "DELETE"
            }
        );

        if (!response.ok) {
            throw new Error("Could not remove content.");
        }

        wishlistItems = wishlistItems.filter(
            item => item.movieId != movieId
        );

        renderWishlist();

    } catch (error) {

        console.error("Remove error:", error);
        alert("Could not remove this content.");
    }
}

// SHOW MOVIE DETAILS

async function showMovieDetails(movieId) {

    try {

        const response = await fetch(
            `${API_URL}/movies/${movieId}`
        );

        if (!response.ok) {
            throw new Error("Could not load movie details.");
        }

        const movie = await response.json();
        selectedMovie = movie;

        document.getElementById("detail-title").textContent =
            movie.title || "Untitled";

        document.getElementById("detail-meta").textContent =
            `${movie.type || "Content"}${movie.year ? " • " + movie.year : ""}`;

        document.getElementById("detail-rating").textContent =
            movie.voteAverage != null
                ? `★ ${Number(movie.voteAverage).toFixed(1)} / 10`
                : "Rating unavailable";

        document.getElementById("detail-genre").textContent =
            movie.genre || "Genre unavailable";

        document.getElementById("detail-plot").textContent =
            movie.plot || "No synopsis available.";

        const poster = document.getElementById("detail-poster");

        if (movie.posterUrl) {

            poster.src = movie.posterUrl.startsWith("http")
                ? movie.posterUrl
                : `https://image.tmdb.org/t/p/w500${movie.posterUrl}`;

            poster.style.display = "block";

        } else {

            poster.removeAttribute("src");
            poster.style.display = "none";
        }

        modal.classList.add("active");

    } catch (error) {

        console.error("Movie details error:", error);
        alert("Could not load content details.");
    }
}

// OPEN TRAILER

async function openTrailer() {

    if (!selectedMovie) return;

    trailerModal.classList.remove("hidden");
    trailerPlayer.innerHTML = "";
    trailerMessage.textContent = "Loading trailer...";

    detailTrailerButton.disabled = true;

    const type = selectedMovie.type;

    try {

        const response = await fetch(
            `${API_URL}/movies/tmdb/${selectedMovie.tmdbId}/trailer?type=${type}`
        );

        if (response.status === 404) {
            trailerMessage.textContent =
                "Sorry, no trailer is available for this title.";
            return;
        }

        if (!response.ok) {
            throw new Error(`HTTP error: ${response.status}`);
        }

        const videoKey = (await response.text()).trim();

        if (!videoKey) {
            trailerMessage.textContent =
                "No trailer is available for this title.";
            return;
        }

        const iframe = document.createElement("iframe");

        iframe.src =
            `https://www.youtube.com/embed/${encodeURIComponent(videoKey)}?autoplay=1`;

        iframe.title = `${selectedMovie.title} trailer`;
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

        detailTrailerButton.disabled = false;
    }
}


// CLOSE TRAILER

function closeTrailer() {

    trailerModal.classList.add("hidden");

    trailerPlayer.innerHTML = "";
    trailerMessage.textContent = "";
}


// TRAILER EVENTS

detailTrailerButton.addEventListener("click", openTrailer);

closeTrailerButton.addEventListener("click", closeTrailer);

trailerModal.addEventListener("click", (event) => {

    if (event.target === trailerModal) {
        closeTrailer();
    }
});

// CLOSE MODAL

closeModalButton.addEventListener("click", () => {
    modal.classList.remove("active");
});

modal.addEventListener("click", (event) => {

    if (event.target === modal) {
        modal.classList.remove("active");
    }
});

document.addEventListener("keydown", (event) => {

   if (event.key === "Escape") {

        if (!trailerModal.classList.contains("hidden")) {
            closeTrailer();
        } else {
            modal.classList.remove("active");
        }
    }
});

// INITIAL LOAD

if (loggedUser && loggedUser.id) {
    loadWishlist();
}

statusFilter.addEventListener("change", renderWishlist);
typeFilter.addEventListener("change", renderWishlist);