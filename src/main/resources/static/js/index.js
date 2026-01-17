const username=document.getElementById("username");
const first_name=localStorage.getItem("first_name");
const token=localStorage.getItem("jwtToken");
const userId=localStorage.getItem("user_id");
let selectedSeat=null;

//Fetch Flights
function loadFlights() {
  console.log("Loading flights...");

  fetch("/flight/flights", {
    method: "GET",
    headers: {
      "Authorization": `Bearer ${token}`
    }
  })
  .then(res => {
    if (!res.ok) throw new Error(`HTTP error! Status: ${res.status}`);
    return res.json();
  })
  .then(data => {
    console.log("Flights received:", data);
    const flightList = document.getElementById("content");
    flightList.innerHTML = "";

    data.forEach(flight => {
      const div = document.createElement("div");
      div.id = `${flight.id}`;
      div.style.border = "1px solid #ccc";
      div.style.margin = "10px";
      div.style.padding = "10px";
      div.style.borderRadius = "10px";

      div.innerHTML = `
      <div class="image"></div>
        <hr>
        <p><strong>Flight Number:</strong> ${flight.flightNumber}</p>
        <p><strong>Route:</strong> ${flight.origin} → ${flight.destination}</p>
        <p><strong>Departure Time:</strong> ${new Date(flight.departureTime).toLocaleString()}</p>
        <p><strong>Arrival Time:</strong> ${new Date(flight.arrivalTime).toLocaleString()}</p>
        <p><strong>Available Seats:</strong> ${flight.availableSeats}</p>
        <p><strong>Price:</strong> ₹${flight.price}</p>
        <button onclick="seatSelection(this.parentElement.id)">Book</button>
      `;
      flightList.appendChild(div);
    });
  })
  .catch(err => {
    console.error("Error fetching flights:", err);
    alert("Failed to load flights. See console for details.");
  });
}

//Fetch bookings
function loadBookings() {
  console.log("loading bookings");

  fetch(`/booking/user/${userId}`, {
    method: "GET",
    headers: { "Authorization": `Bearer ${token}` }
  })
  .then(res => {
    if (!res.ok) throw new Error(`HTTP error! status: ${res.status}`);
    return res.json();
  })
  .then(data => {
    const bookingsList = document.getElementById("content");
    bookingsList.innerHTML = "";

    data.forEach(booking => {
      const div = document.createElement("div");
      div.id = `${booking.id}`;
      div.style.border = "1px solid #ccc";
      div.style.margin = "10px";
      div.style.padding = "10px";
      div.style.borderRadius = "10px";

      div.innerHTML = `
        <p><strong>Flight number:</strong> ${booking.flightNumber}</p>
        <p><strong>Route:</strong> ${booking.origin} → ${booking.destination}</p>
        <p><strong>Seat number:</strong> ${booking.seatNumber}</p>
        <p><strong>Booking status:</strong> ${booking.status}</p>
        <p><strong>Booking date:</strong> ${new Date(booking.bookingDate).toLocaleString()}</p>
        <button onclick="cancelBooking(this.parentElement.id)">Cancel</button>
      `;
      bookingsList.appendChild(div);
    });
  })
  .catch(err => {
    console.error("Booking fetch failed:", err.message); // Helpful log
    const bookingsList = document.getElementById("content");
    bookingsList.innerHTML = "";
    const h2 = document.createElement("h2");
    h2.textContent = "You have no bookings";
    bookingsList.appendChild(h2);
  });
}
//loadFlights();
//loadBookings();

window.addEventListener("DOMContentLoaded",()=>{
const token=localStorage.getItem("jwtToken");
if(!token) {
window.location.href="login.html";
}
});

//Search flight by origin and destination
function attachSearchFormListener() {
  const form = document.getElementById("flightSearch");
    if (!form) return;

  form.addEventListener("submit", async function (e) {
    e.preventDefault();

    const origin = document.getElementById("origin").value;
    const destination = document.getElementById("destination").value;

    if (!token) {
      alert("Session expired. Please log in again.");
      window.location.href = "login.html";
      return;
    }

    fetch(`/flight/search?origin=${origin}&destination=${destination}`, {
      method: "GET",
      headers: { "Authorization": `Bearer ${token}` }
    })
    .then(res => {
      if (!res.ok) throw new Error(`HTTP error! status: ${res.status}`);
      return res.json();
    })
    .then(data => {
      const searchFlightList = document.getElementById("searchResults");
      searchFlightList.innerHTML = "";
      data.forEach(flight => {
        const div = document.createElement("div");
        div.id = `${flight.id}`;
        div.style.border = "1px solid #ccc";
        div.style.margin = "10px";
        div.style.padding = "10px";
        div.style.borderRadius = "10px";
        div.classList.add("flight");
        div.innerHTML = `
          <div class=image></div>
          <hr>
          <p><strong>Flight Number:</strong> ${flight.flightNumber}</p>
          <p><strong>Route:</strong> ${flight.origin} → ${flight.destination}</p>
          <p><strong>Departure Time:</strong> ${new Date(flight.departureTime).toLocaleString()}</p>
          <p><strong>Arrival Time:</strong> ${new Date(flight.arrivalTime).toLocaleString()}</p>
          <p><strong>Available Seats:</strong> ${flight.availableSeats}</p>
          <p><strong>Price:</strong> ₹${flight.price}</p>
          <button onclick="seatSelection(this.parentElement.id)">Book</button>
        `;
        searchFlightList.appendChild(div);
      });
    })
    .catch(err => {
      const searchFlightList = document.getElementById("searchResults");
      searchFlightList.innerHTML = "";
      const h2 = document.createElement("h2");
      h2.textContent = "Flights are not available for this route";
      searchFlightList.appendChild(h2);
      console.error("Search failed:", err.message);
    });
  });
}
function toggleUserPanel() {
      const panel = document.getElementById("userPanel");
      if (panel.classList.contains("open")) {
        panel.classList.remove("open");
      } else {

        document.getElementById("fullName").textContent =localStorage.getItem("first_name")+" "+localStorage.getItem("last_name");
        document.getElementById("email").textContent = localStorage.getItem("email");
        document.getElementById("phoneNumber").textContent = localStorage.getItem("phone_number");
        document.getElementById("role").textContent = localStorage.getItem("role");
        panel.classList.add("open");
      }
}

function loadHome() {
const h2=document.createElement("h2");
h2.textContent="Welcome " + localStorage.getItem("first_name") +" !";
const content=document.getElementById("content");
content.innerHTML="";
content.appendChild(h2);
}

function loadSection(section) {

switch(section) {
case 'home':loadHome();
             break;
case 'flight':loadFlights();
               break;
case 'bookings':loadBookings();
               break;
case 'search':content.innerHTML = `
                  <form style="width:600px;">
                  <fieldset style="border: 2px solid #007bff; border-radius: 10px; padding: 20px;">
                      <legend style="font-weight: bold; font-size: 1.2rem;">Search Flights</legend>

                      <label for="origin">Origin:</label>
                      <input type="text" id="origin" required />

                      <label for="destination">Destination:</label>
                      <input type="text" id="destination" required />

                    <button type="submit">Search</button>
                  </fieldset>
                  </form>
                  <div id="searchResults" style="margin-top: 20px;"></div>
                `;
                attachSearchFormListener();
                break;
}}

function seatSelection(flightId) {
  const container = document.getElementById("content");
  container.innerHTML = "";

  fetch(`/booking/seates/${flightId}`, { // fixed endpoint
    method: "GET",
    headers: { "Authorization": `Bearer ${token}` }
  })
  .then(res => {
    if (!res.ok) throw new Error(`HTTP error! status: ${res.status}`);
    return res.json();
  })
  .then(data => {
    // Styling container
    container.style.width = "600px";
    container.style.display = "flex";
    container.style.flexWrap = "wrap";
    container.style.gap = "10px";
    container.style.marginTop = "20px";

    for (let i = 1; i <= 50; i++) {
      const seatDiv = document.createElement("div");
      seatDiv.classList.add("seat");
      seatDiv.dataset.seatNumber = i;
      seatDiv.textContent = `Seat ${i}`;
      seatDiv.style.border = "1px solid #ccc";
      seatDiv.style.padding = "10px";
      seatDiv.style.borderRadius = "5px";
      seatDiv.style.width = "80px";
      seatDiv.style.textAlign = "center";
      seatDiv.style.cursor = "pointer";

      if (data.includes(i)) {
        seatDiv.classList.add("booked");
        seatDiv.textContent = "Booked";
        seatDiv.style.backgroundColor = "#888";
        seatDiv.style.color = "#fff";
        seatDiv.style.cursor = "not-allowed";
      } else {
        seatDiv.addEventListener("click", () => {
          if (selectedSeat === i) {
            seatDiv.classList.remove("selected");
            seatDiv.style.backgroundColor = "";
            selectedSeat = null;
          } else {
            document.querySelectorAll(".seat").forEach(s => {
              s.classList.remove("selected");
              s.style.backgroundColor = "";
            });
            seatDiv.classList.add("selected");
            seatDiv.style.backgroundColor = "#4CAF50"; // green highlight
            selectedSeat = i;
          }
        });
      }
      container.appendChild(seatDiv);
    }

    // Confirm Button
    const confirmBtn = document.createElement("button");
    confirmBtn.textContent = "Confirm Booking";
    confirmBtn.style.marginTop = "20px";
    confirmBtn.style.padding = "10px 20px";
    confirmBtn.style.fontSize = "16px";
    confirmBtn.addEventListener("click", () => {
      if (!selectedSeat) {
        alert("Please select a seat first!");
        return;
      }
      confirmBtn.disabled = true;
       confirmBtn.textContent = "Booking...";

      const bookingData = {
          flightId: parseInt(flightId),
          userId: parseInt(userId),
          bookingDate: new Date().toISOString(), // or local datetime
          seatNumber: selectedSeat
        };

      fetch("/booking/book", {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
          "Authorization": `Bearer ${token}`
        },
        body: JSON.stringify(bookingData)
      })
      .then(res => {
        if (!res.ok) throw new Error(`HTTP error! Status: ${res.status}`);
        return res.text();
      })
      .then(msg => {
        alert("Booking successful!");
        seatSelection(flightId); // reload seat layout
        loadSection("bookings");
      })
      .catch(err => {
        console.error("Booking failed:", err);
        alert("Booking failed: " + err.message);
      });
    });

    container.appendChild(confirmBtn);
  })
  .catch(err => {
    console.error("Seat loading failed:", err.message);
    container.textContent = "Failed to load seat map.";
  });
}


function cancelBooking(bookingId) {
const div=document.getElementById(bookingId);
const button=div.querySelector("button");
const container=document.getElementById("container");

button.disable=true;
button.textContent="Canceling Booking...";

fetch(`/booking/${bookingId}`,{
method:"DELETE",
headers:{"Content-Type": "application/json",
         "Authorization": `Bearer ${token}`}
})
.then(res=> {
if(!res.ok) throw new Error(`HTTP error! Status: ${res.status}`);
return res.text();
})
.then(msg=>{
alert("Booking canceled successfully! check your mail for confirmation");
loadBookings();
})
.catch(err=>{
console.error("Booking cancelation failed:",err.message);
container.textContent="Failed to cancel booking";
});

}

loadSection('home');

const firstName = localStorage.getItem("first_name") || "";
const lastName = localStorage.getItem("last_name") || "";

const initials = (firstName[0] || "") + (lastName[0] || "");
document.getElementById("userAvatar").textContent = initials.toUpperCase();