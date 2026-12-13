console.log("AUTH.JS FOI CARREGADO!");
const registerForm = document.getElementById("register-form");
const registerMessage = document.getElementById("register-message");
const loginForm = document.getElementById("login-form");
const loginMessage = document.getElementById("login-message");
let isRegistering = false;
let registrationRedirecting = false;

if (registerForm) {
    registerForm.addEventListener("submit", async function (event) {
        event.preventDefault();

        if (isRegistering || registrationRedirecting) {
            return;
        }

        isRegistering = true;

        console.log("Starting registration...");

        const name = document.getElementById("name").value.trim();
        const email = document.getElementById("email").value.trim();
        const password = document.getElementById("password").value;
        const confirmPassword = document.getElementById("confirm-password").value;
        const submitButton = registerForm.querySelector('button[type="submit"]');

        if (password !== confirmPassword) {
            registerMessage.textContent = "Passwords do not match.";
            registerMessage.style.color = "#ff6b6b";
            isRegistering = false;
            submitButton.disabled = false;
            return;
        }

        const userData = {
            name,
            email,
            password,
            bio: " ",
            pictureUrl: ""
        };

        

        try {
            submitButton.disabled = true;
            registerMessage.textContent = "Creating your account...";

            const response = await fetch("http://localhost:8080/api/users", {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify(userData)
            });

            if (!response.ok) {
                throw new Error("Registration failed.");
            }

            if (registrationRedirecting) return;

            registrationRedirecting = true;

            registerMessage.textContent = "Account created successfully!";
            submitButton.disabled = true;

            window.location.replace("login.html");
            return;
        } catch (error) {
            console.error("Registration error:", error);

            registerMessage.textContent =
                "Could not create your account. Check your information or try another email.";

            registerMessage.style.color = "#ff6b6b";
            submitButton.disabled = false;
            isRegistering = false;
        }
    });
}


if (loginForm) {

    loginForm.addEventListener("submit", async function (event) {

        event.preventDefault();
        const email = document.getElementById("email").value.trim();
        const password = document.getElementById("password").value;

        const userLogin = {
            email:email,
            password:password
        };

        try{
            loginMessage.textContent = "doing the authentication";
            loginMessage.style.color = "var(--text-muted)";

            const response = await fetch("http://localhost:8080/api/users/login",{
                method: "POST",

                headers: {
                    "Content-Type":"application/json"
                },

                body: JSON.stringify(userLogin)
                }
            );
            
            if(response.ok){
                const user = await response.json();

                console.log(user);

                loginMessage.textContent = "Authentication successful!";
                loginMessage.style.color = "#4ade80";
                await redirectAfterLogin(user);
            } else {

                loginMessage.textContent ="Could not login your account. Check your information or try another email.";
                loginMessage.style.color = "#ff6b6b";
            }

        }catch(error){

            loginMessage.textContent =
                "Could not connect to the server. Please try again.";

            loginMessage.style.color = "#ff6b6b";

            console.error("login error:", error);

        }

        
    })
}

window.addEventListener("pageshow", function () {
    isRegistering = false;

    if (registerForm) {
        const submitButton = registerForm.querySelector('button[type="submit"]');
        submitButton.disabled = false;
    }
});

async function redirectAfterLogin(user) {

    sessionStorage.setItem("loggedUser", JSON.stringify(user));

    try {
        const response = await fetch(
            `http://localhost:8080/api/preferences/${user.id}/exists`
        );

        if (!response.ok) {
            throw new Error("Could not verify preferences.");
        }

        const hasPreferences = await response.json();

        if (hasPreferences) {
            window.location.assign("home.html");
        } else {
            window.location.assign("preferences.html");
        }

    } catch (error) {
        console.error("Redirect error:", error);
        window.location.assign("preferences.html");
    }
}

window.addEventListener("beforeunload", function () {
    console.log("Leaving register page...");
});