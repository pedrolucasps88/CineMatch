
const API_URL = "http://localhost:8080/api";

const loggedUser = JSON.parse(
    sessionStorage.getItem("loggedUser") || "null"
);

// HTML ELEMENTS
const profileMessage = document.getElementById("profile-message");
const logoutButton = document.getElementById("logout-button");

const profileName = document.getElementById("profile-name");
const profileEmail = document.getElementById("profile-email");
const profileBio = document.getElementById("profile-bio");
const profilePicture = document.getElementById("profile-picture");
const picturePlaceholder = document.getElementById("profile-picture-placeholder");
const profileInitials = document.getElementById("profile-initials");

const editButton = document.getElementById("edit-profile-button");
const editForm = document.getElementById("edit-profile-form");
const cancelEditButton = document.getElementById("cancel-edit-button");

const editName = document.getElementById("edit-name");
const editBio = document.getElementById("edit-bio");
const editPicture = document.getElementById("edit-picture");

// CHECK LOGIN
if (!loggedUser || !loggedUser.id) {
    window.location.href = "login.html";
}

// LOGOUT
logoutButton.addEventListener("click", () => {
    sessionStorage.removeItem("loggedUser");
    window.location.href = "../index.html";
});

// LOAD PROFILE
async function loadProfile() {
    profileMessage.textContent = "Loading your profile...";

    try {
        const response = await fetch(`${API_URL}/users/${loggedUser.id}`);

        if (!response.ok) {
            throw new Error("Could not load profile.");
        }

        const user = await response.json();

        displayProfile(user);
        profileMessage.textContent = "";

        // LOAD STATISTICS AFTER PROFILE
        loadStatistics();

    } catch (error) {
        console.error("Profile error:", error);
        profileMessage.textContent = "Could not load your profile.";
        profileMessage.className = "status-message error";
    }
}

// DISPLAY PROFILE INFORMATION
function displayProfile(user) {
    profileName.textContent = user.name || "User";
    profileEmail.textContent = user.email || "No email available";
    profileBio.textContent = user.bio || "No bio added yet.";

    const initials = (user.name || "?")
        .trim()
        .split(/\s+/)
        .slice(0, 2)
        .map(part => part.charAt(0).toUpperCase())
        .join("");

    profileInitials.textContent = initials || "?";

    if (user.pictureUrl) {
        profilePicture.src = user.pictureUrl;
        profilePicture.style.display = "block";
        picturePlaceholder.style.display = "none";

        profilePicture.onerror = () => {
            profilePicture.style.display = "none";
            picturePlaceholder.style.display = "flex";
        };
    } else {
        profilePicture.removeAttribute("src");
        profilePicture.style.display = "none";
        picturePlaceholder.style.display = "flex";
    }

    // FILL EDIT FORM
    editName.value = user.name || "";
    editBio.value = user.bio || "";
    editPicture.value = user.pictureUrl || "";
}

// OPEN EDIT FORM
editButton.addEventListener("click", () => {
    editForm.classList.remove("hidden");
    editButton.classList.add("hidden");
});

// CANCEL EDIT
cancelEditButton.addEventListener("click", () => {
    editForm.classList.add("hidden");
    editButton.classList.remove("hidden");
});

// SAVE PROFILE
editForm.addEventListener("submit", async (event) => {
    event.preventDefault();

    const updatedUser = {
        name: editName.value.trim(),
        bio: editBio.value,
        pictureUrl: editPicture.value.trim()
    };

    if (!updatedUser.name) {
        alert("Name cannot be empty.");
        return;
    }

    try {
        const response = await fetch(`${API_URL}/users/${loggedUser.id}`, {
            method: "PUT",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(updatedUser)
        });

        if (!response.ok) {
            throw new Error("Could not update profile.");
        }

        // UPDATE DISPLAY
        displayProfile({
            ...updatedUser,
            email: profileEmail.textContent
        });

        editForm.classList.add("hidden");
        editButton.classList.remove("hidden");

        profileMessage.textContent = "Profile updated successfully!";
        profileMessage.className = "status-message";

    } catch (error) {
        console.error("Update profile error:", error);
        alert("Could not update your profile.");
    }
});

async function loadStatistics() {

    try {

        // Load wishlist statistics
        const wishlistResponse = await fetch(
            `${API_URL}/watchlist/${loggedUser.id}`
        );

        if (!wishlistResponse.ok) {
            throw new Error("Could not load wishlist statistics.");
        }

        const items = await wishlistResponse.json();

        document.getElementById("wishlist-count").textContent =
            items.length;

        document.getElementById("watched-count").textContent =
            items.filter(item => item.watched).length;


        // Load rating statistics
        const ratingsResponse = await fetch(
            `${API_URL}/ratings/user/${loggedUser.id}`
        );

        if (!ratingsResponse.ok) {
            throw new Error("Could not load rating statistics.");
        }

        const ratings = await ratingsResponse.json();

        const likes = ratings.filter(
            rating => rating.type === "LIKE"
        ).length;

        const dislikes = ratings.filter(
            rating => rating.type === "DISLIKE"
        ).length;

        document.getElementById("liked-count").textContent = likes;

        document.getElementById("disliked-count").textContent = dislikes;

    } catch (error) {

        console.error("Statistics error:", error);

        document.getElementById("wishlist-count").textContent = "—";
        document.getElementById("watched-count").textContent = "—";
        document.getElementById("liked-count").textContent = "—";
        document.getElementById("disliked-count").textContent = "—";

    }
}

// INITIAL LOAD
if (loggedUser && loggedUser.id) {
    loadProfile();
}
