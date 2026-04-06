const API_BASE = "http://api.java-html.local:8080";

const pageBody = document.getElementById("pageBody");
const listView = document.getElementById("listView");
const detailView = document.getElementById("detailView");
const resourcesContainer = document.getElementById("resourcesContainer");

const resourceTitle = document.getElementById("resourceTitle");
const resourceSubtitle = document.getElementById("resourceSubtitle");
const resourceText = document.getElementById("resourceText");
const backBtn = document.getElementById("backBtn");

function showListView() {
  listView.classList.remove("hidden");
  detailView.classList.add("hidden");

  pageBody.style.background = "radial-gradient(#FCE0C0, #A65000)";
}

function showDetailView(resource) {
  listView.classList.add("hidden");
  detailView.classList.remove("hidden");

  resourceTitle.textContent = resource.title;
  resourceSubtitle.textContent = resource.subtitle;
  resourceText.textContent = resource.text;

  pageBody.style.background = resource.theme.background;
  resourceTitle.style.color = resource.theme.titleColor;
  resourceSubtitle.style.color = resource.theme.subtitleColor;
  backBtn.style.borderColor = resource.theme.buttonBorder;

  backBtn.onmouseenter = () => {
    backBtn.style.backgroundColor = resource.theme.buttonHover;
    backBtn.style.color = "white";
  };

  backBtn.onmouseleave = () => {
    backBtn.style.backgroundColor = "white";
    backBtn.style.color = "black";
  };
}

async function loadResources() {
  try{
    const res = await fetch(`${API_BASE}/api/resources`);
    if (!res.ok) {
        throw new Error(`HTTP ${res.status}`);
    }

    const data = await res.json();
    resourcesContainer.innerHTML = "";

    data.resources.forEach((resource) => {
        const separator = document.createElement("h2");
        separator.style.color = "#FFF30A";
        separator.innerHTML = "🌜 ------------------------------------------ 🌛";

        const button = document.createElement("button");
        button.className = "button button1";
        button.textContent = resource.name;
        button.onclick = async () => {
        const detailRes = await fetch(`${API_BASE}/api/resources/${resource.id}`);
        const detail = await detailRes.json();
        showDetailView(detail);
        };

        resourcesContainer.appendChild(separator);
        resourcesContainer.appendChild(button);
    });

    const lastSeparator = document.createElement("h2");
    lastSeparator.style.color = "#FFF30A";
    lastSeparator.innerHTML = "🌜 ------------------------------------------ 🌛";
    resourcesContainer.appendChild(lastSeparator);
  } catch (err) {
    resourcesContainer.innerHTML = `<p style="color:white;font-size:24px;">Failed to load resources: ${err.message}</p>`;
    console.error(err);
  }
}

backBtn.onclick = () => {
  showListView();
};

loadResources();
showListView();