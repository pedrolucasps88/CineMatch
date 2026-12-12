const registerForm = document.getElementById("register-form");
const registerMessage = document.getElementById("register-message");
const loginForm = document.getElementById("login-form");
const loginMessage = document.getElementById("login-message");

if (registerForm) {
    registerForm.addEventListener("submit", async function (event) {

        event.preventDefault();
        const name = document.getElementById("name").value.trim();
        const email = document.getElementById("email").value.trim();
        const password = document.getElementById("password").value;
        const confirmPassword = document.getElementById("confirm-password").value;

        if (password !== confirmPassword) {
            registerMessage.textContent = "Passwords do not match.";
            registerMessage.style.color = "#ff6b6b";
            return;
        }

        const userData = {
            name:name,
            email:email,
            password: password,
            bio: " ",
            pictureUrl:""
        };

        try{
            registerMessage.textContent = "Creating your account...";
            registerMessage.style.color = "var(--text-muted)";

            const response = await fetch("http://localhost:8080/api/users",{
                method: "POST",

                headers: {
                    "Content-Type":"application/json"
                },

                body: JSON.stringify(userData)
                }
            );

            if (response.ok) {

                registerMessage.textContent = "Account created successfully!";
                registerMessage.style.color = "#4ade80";

                registerForm.reset();
            } else {

                registerMessage.textContent ="Could not create your account. Check your information or try another email.";
                registerMessage.style.color = "#ff6b6b";
            }


        } catch(error){
            registerMessage.textContent =
                "Could not connect to the server. Please try again.";

            registerMessage.style.color = "#ff6b6b";

            console.error("Registration error:", error);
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
                sessionStorage.setItem("loggedUser", JSON.stringify(user));

                loginForm.reset();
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