async function suggestCrop() {
    console.log("Button clicked");

    const location = document.getElementById("location").value.trim();
    const soil = document.getElementById("soil").value;
    const weather = document.getElementById("weather").value;

    const resultBox = document.getElementById("result");
    const resultStatus = document.getElementById("resultStatus");
    const cropResult = document.getElementById("cropResult");

    const cropName = document.getElementById("cropName");
    const cropTemperature = document.getElementById("cropTemperature");
    const cropTip = document.getElementById("cropTip");
    const resultLocation = document.getElementById("resultLocation");

    // Keep the result-card HTML intact. Never replace resultBox.innerHTML/textContent.
    resultBox.classList.add("show-result");
    resultStatus.textContent = "";
    cropResult.hidden = true;

    if (!location || !soil || !weather) {
        resultStatus.textContent = "⚠ Please fill all fields.";
        return;
    }

    resultStatus.textContent = "⏳ Getting crop suggestions...";

    try {
        const params = new URLSearchParams({
            location: location,
            soil: soil,
            weather: weather
        });

        const response = await fetch(
            `http://localhost:8080/suggest?${params.toString()}`
        );

        if (!response.ok) {
            throw new Error(`Request failed: ${response.status}`);
        }

        const data = await response.json();

        // Use textContent so API data is rendered as text, not executable HTML.
        cropName.textContent = data.crop ?? "Not available";
        cropTemperature.textContent =
            data.temperature != null ? `${data.temperature} °C` : "N/A";
        cropTip.textContent = data.tip ?? "No tip available.";
        resultLocation.textContent = `📍 ${location}`;

        resultStatus.textContent = "";
        cropResult.hidden = false;

        console.log("Result displayed:", data);
    } catch (error) {
        resultStatus.textContent =
            `⚠ Unable to get crop suggestions. ${error.message}`;
        console.error("Crop suggestion error:", error);
    }
}

function getLocation() {
    if (!navigator.geolocation) {
        alert("Geolocation not supported");
        return;
    }

    navigator.geolocation.getCurrentPosition(
        function (position) {
            const lat = position.coords.latitude;
            const lon = position.coords.longitude;

            console.log("Lat:", lat, "Lon:", lon);

            fetch(`http://localhost:8080/location?lat=${lat}&lon=${lon}`)
                .then(response => {
                    if (!response.ok) {
                        throw new Error(`Location request failed: ${response.status}`);
                    }
                    return response.text();
                })
                .then(city => {
                    document.getElementById("location").value = city;
                })
                .catch(error => {
                    console.error("Location error:", error);
                    alert("Unable to detect your city. Please enter it manually.");
                });
        },
        function (error) {
            console.error("Geolocation error:", error);
            alert("Location permission was denied or location is unavailable. Please enter your city manually.");
        }
    );
}
