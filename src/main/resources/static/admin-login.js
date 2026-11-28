document.getElementById("adminLoginForm")
    .addEventListener("submit", async function(event) {

        event.preventDefault();

        const username =
            document.getElementById("username").value;

        const password =
            document.getElementById("password").value;

        try {
            const response = await fetch("/admin/login", {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                credentials: "same-origin",
                body: JSON.stringify({
                    username: username,
                    password: password
                })
            });

            const result = await response.text();

            if (response.ok &&
                result.toLowerCase().includes("successful")) {

                alert("Admin Login Successful!");
                window.location.href = "/admin.html";

            } else {
                alert("Login failed: " + result);
            }

        } catch (error) {
            console.error(error);
            alert("Login failed! Check whether the server is running.");
        }
    });