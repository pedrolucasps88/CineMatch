console.log("PREFERENCES.JS CARREGOU");

const API_URL = "http://localhost:8080/api";

const user = JSON.parse(sessionStorage.getItem("loggedUser"));
console.log("Logged user:", user);
console.log("User ID:", user?.id);

const genresContainer = document.getElementById("genresContainer");
const preferencesTitle = document.getElementById("preferencesTitle");
const preferencesDescription = document.getElementById("preferencesDescription");
const stepIndicator = document.getElementById("stepIndicator");
const progressBar = document.getElementById("progressBar");
const backButton = document.getElementById("backButton");
const continueButton = document.getElementById("continueButton");

let currentStep = "movies";
let moviePreferences = [];
let seriesPreferences = [];

if (!user || !user.id) {
    console.error("Usuário não encontrado. Redirecionando para login.");
    alert("User session not found!");
    window.location.href = "register.html";
}

async function loadGenres(mediaType) {

    let endpoint;

    if (mediaType === "movies") {
        endpoint = "/tmdb/genres/movies";
    } else {
        endpoint = "/tmdb/genres/series";
    }

    try {

        const response = await fetch(API_URL + endpoint);

        if (!response.ok) {
            throw new Error("Could not load genres.");
        }

        const data = await response.json();

        return data.genres;

    } catch (error) {

        console.error("Error loading genres:", error);

        alert("Could not load genres. Please try again.");

        return [];
    }
}


function displayGenres(genres, mediaType) {

    genresContainer.innerHTML = "";

    genres.forEach(genre => {

        const card = document.createElement("div");
        card.classList.add("genre-card");

        const header = document.createElement("div");
        header.classList.add("genre-header");

        const label = document.createElement("label");
        label.textContent = genre.name;

        const value = document.createElement("span");
        value.classList.add("genre-value");
        value.textContent = "0/10";

        const slider = document.createElement("input");
        slider.type = "range";
        slider.min = 0;
        slider.max = 10;
        slider.step = 1;
        slider.value = 0;
        slider.classList.add("genre-slider");
        slider.dataset.genreId = genre.id;
        slider.dataset.genreName = genre.name;

        slider.addEventListener("input", () => {
            value.textContent = `${slider.value}/10`;
        });

        header.appendChild(label);
        header.appendChild(value);

        card.appendChild(header);
        card.appendChild(slider);

        genresContainer.appendChild(card);

    });
}


function collectPreferences(mediaType) {

    const sliders = genresContainer.querySelectorAll(".genre-slider");

    const preferences = [];

    sliders.forEach(slider => {

        const preference = {
            userId: user.id,
            tmdbGenreId: Number(slider.dataset.genreId),
            genre: slider.dataset.genreName,
            initialWeight: Number(slider.value) * 10
        };

        preferences.push(preference);

    });

    if (mediaType === "movies") {
        moviePreferences = preferences;
    } else {
        seriesPreferences = preferences;
    }
}


async function showStep(mediaType) {

    currentStep = mediaType;

    const isMovies = mediaType === "movies";

    preferencesTitle.textContent = isMovies
        ? "What kind of movies do you like?"
        : "What kind of series do you like?";

    preferencesDescription.textContent = isMovies
        ? "Choose the genres you enjoy watching."
        : "Now tell us what kind of series you enjoy.";

    stepIndicator.textContent = isMovies
        ? "STEP 1 OF 2"
        : "STEP 2 OF 2";

    progressBar.style.width = isMovies ? "50%" : "100%";

    backButton.hidden = isMovies;

    continueButton.textContent = isMovies
        ? "Continue to series"
        : "Finish";

    const genres = await loadGenres(mediaType);

    displayGenres(genres, mediaType);
}


continueButton.addEventListener("click", async () => {

    collectPreferences(currentStep);

    if (currentStep === "movies") {

        await showStep("series");

    } else {

        await savePreferences();

    }

});

backButton.addEventListener("click", async () => {

    collectPreferences("series");

    await showStep("movies");

});


async function savePreferences() {

    const allPreferences = [
        ...moviePreferences,
        ...seriesPreferences
    ];

    const uniquePreferences = Array.from(
        new Map(
            allPreferences.map(preference => [
                preference.tmdbGenreId,
                preference
            ])
        ).values()
    );

    const requestBody = {
        userId: user.id,
        preferences: uniquePreferences
    };

    try {

        continueButton.disabled = true;
        continueButton.textContent = "Saving...";

        const response = await fetch(API_URL + "/preferences/bulk", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(requestBody)
        });

        if (!response.ok) {
            throw new Error("Could not save preferences.");
        }

        window.location.href = "home.html";

    } catch (error) {

        console.error("Error saving preferences:", error);

        alert("There was a problem saving your preferences.");

        continueButton.disabled = false;
        continueButton.textContent = "Finish";
    }
}

showStep("movies");