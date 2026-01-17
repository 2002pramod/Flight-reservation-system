// ✅ LOGIN
document.getElementById("loginForm")?.addEventListener("submit", async function (e) {
  e.preventDefault();

  const email = document.getElementById("email").value;
  const password = document.getElementById("password").value;

  const response = await fetch(`/auth/login?email=${email}&password=${password}`, {
    method: "POST",
    headers: { "Content-Type": "application/json" }
  });

  const data = await response.json();
  if (response.status == 200) {
    localStorage.setItem("jwtToken", data.token);
    localStorage.setItem("first_name", data.first_name);
    localStorage.setItem("last_name", data.last_name);
    localStorage.setItem("phone_number", data.phone_number);
    localStorage.setItem("user_id", data.id);
    localStorage.setItem("email", data.email);
    localStorage.setItem("role", data.role);

    const token = localStorage.getItem("jwtToken");
    const targetUrl = data.role === "ADMIN" ? "/admindashboard" : "/home";

    // Fetch the target HTML and load it
    fetch(targetUrl, {
      method: "GET",
      headers: { "Authorization": `Bearer ${token}` }
    })
      .then(res => {
        if (!res.ok) {
          throw new Error(`Failed to load ${targetUrl}: ${res.status}`);
        }
        return res.text();
      })
      .then(html => {
        document.open();
        document.write(html);
        document.close();
      })
      .catch(err => {
        console.error(err);
        alert("Failed to load the dashboard. Please try again.");
      });
  } else if (response.status == 404) {
    alert("You are not registered. Please register.");
    window.location.href = "/register.html";
  } else if (response.status == 401) {
    alert("Invalid credentials.");
  } else {
    alert("Login failed. Status: " + response.status);
  }
});



// ✅ REGISTER
document.getElementById("registerForm")?.addEventListener("submit", async function (e) {
  e.preventDefault();
  try {
    const email = document.getElementById("email").value;
    const password = document.getElementById("password").value;
    const first_name = document.getElementById("first_name").value;
    const last_name = document.getElementById("last_name").value;
    const phone_number = document.getElementById("phone_number").value;
    const role = document.getElementById("role").value;

    const response = await fetch("/auth/register", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ email, password, first_name, last_name, phone_number, role }),
    });

    if (response.status === 201) {
      alert("Registered successfully. Please login.");
      window.location.href = "/login.html";
    } else if (response.status === 400) {
      alert("This email is already registered. Please use another.");
    } else {
      alert("Something went wrong. Status: " + response.status);
    }

  } catch (error) {
    console.error("Registration failed:", error);
    alert("Registration failed: " + error.message);
  }
});




// ✅ PROTECT PAGES ON LOAD
window.onload = function () {
  const token = localStorage.getItem("jwtToken"); // ✅ FIXED: typo (was 'licalStorage')

  const protectedPages = ["/index.html", "/adminDashboard.html"]; // ✅ Add more if needed
  const currentPage = window.location.pathname;

  if (!token && protectedPages.includes(currentPage)) {
    window.location.href = "/login.html";
  }
};


// ✅ LOGOUT
function logout() {
  localStorage.clear();
  window.location.href = "/login.html"; // ✅ redirect to login
}
