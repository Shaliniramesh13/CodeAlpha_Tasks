// ============================================================
// AI Chatbot - Frontend logic
// Talks to the Java backend REST API (see backend/ ChatServer)
// ============================================================

// Relative path works because this file is now served by the same Java
// backend that exposes the API (combined single-server setup).
const API_BASE_URL = "/api";

const chatMessages = document.getElementById("chatMessages");
const userInput = document.getElementById("userInput");
const sendBtn = document.getElementById("sendBtn");
const typingIndicator = document.getElementById("typingIndicator");
const botStatus = document.getElementById("botStatus");
const quickReplies = document.getElementById("quickReplies");

// Unique session id per browser tab, so backend can log conversations per-session
const sessionId = "session-" + Math.random().toString(36).substring(2, 12);

document.getElementById("initialTime").textContent = formatTime(new Date());

// --- Health check on load ---------------------------------------------------
checkBackendHealth();

async function checkBackendHealth() {
    try {
        const res = await fetch(`${API_BASE_URL}/health`);
        if (res.ok) {
            setStatus(true);
        } else {
            setStatus(false);
        }
    } catch (err) {
        setStatus(false);
    }
}

function setStatus(online) {
    const dot = botStatus.querySelector(".status-dot");
    dot.classList.remove("online", "offline");
    dot.classList.add(online ? "online" : "offline");
    botStatus.lastChild.textContent = online ? " Online" : " Offline - start the Java backend";
}

// --- Sending messages --------------------------------------------------------
sendBtn.addEventListener("click", () => sendMessage());
userInput.addEventListener("keypress", (e) => {
    if (e.key === "Enter") sendMessage();
});

quickReplies.addEventListener("click", (e) => {
    if (e.target.classList.contains("quick-btn")) {
        sendMessage(e.target.dataset.msg);
    }
});

async function sendMessage(overrideMessage) {
    const message = (overrideMessage ?? userInput.value).trim();
    if (!message) return;

    appendMessage(message, "user");
    userInput.value = "";
    showTyping(true);

    try {
        const res = await fetch(`${API_BASE_URL}/chat`, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ sessionId, message })
        });

        if (!res.ok) throw new Error("Server responded with " + res.status);

        const data = await res.json();
        setStatus(true);

        // slight delay so the typing indicator feels natural
        setTimeout(() => {
            showTyping(false);
            appendMessage(data.response, "bot");
        }, 400 + Math.random() * 400);

    } catch (err) {
        setStatus(false);
        showTyping(false);
        appendMessage(
            "⚠️ I can't reach the backend right now. Please make sure the Java server is running on port 8080.",
            "bot"
        );
        console.error(err);
    }
}

function appendMessage(text, sender) {
    const wrapper = document.createElement("div");
    wrapper.className = `message ${sender}-message`;

    const bubble = document.createElement("div");
    bubble.className = "message-bubble";
    bubble.textContent = text;

    const time = document.createElement("span");
    time.className = "message-time";
    time.textContent = formatTime(new Date());

    wrapper.appendChild(bubble);
    wrapper.appendChild(time);
    chatMessages.appendChild(wrapper);

    chatMessages.scrollTop = chatMessages.scrollHeight;
}

function showTyping(visible) {
    typingIndicator.style.display = visible ? "block" : "none";
    if (visible) chatMessages.scrollTop = chatMessages.scrollHeight;
}

function formatTime(date) {
    return date.toLocaleTimeString([], { hour: "2-digit", minute: "2-digit" });
}
