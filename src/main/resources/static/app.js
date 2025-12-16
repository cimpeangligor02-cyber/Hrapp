const $ = (id) => document.getElementById(id);

function getToken(){ return localStorage.getItem("token"); }
function setToken(t){ localStorage.setItem("token", t); }
function clearToken(){ localStorage.removeItem("token"); }

async function api(path, opts = {}) {
  const token = getToken();
  const res = await fetch(path, {
    ...opts,
    headers: {
      "Content-Type": "application/json",
      ...(token ? { "Authorization": "Bearer " + token } : {}),
      ...(opts.headers || {})
    }
  });
  if (!res.ok) throw new Error(await res.text());
  const ct = res.headers.get("content-type") || "";
  return ct.includes("application/json") ? res.json() : res.text();
}

function setView(isLoggedIn){
  $("loginView").classList.toggle("hidden", isLoggedIn);
  $("appView").classList.toggle("hidden", !isLoggedIn);
  $("logoutBtn").classList.toggle("hidden", !isLoggedIn);
}

function parseJwt(token) {
  try {
    const payload = token.split(".")[1];
    const json = atob(payload.replace(/-/g, "+").replace(/_/g, "/"));
    return JSON.parse(decodeURIComponent([...json].map(c => "%" + c.charCodeAt(0).toString(16).padStart(2, "0")).join("")));
  } catch { return null; }
}

let selectedEmployeeId = null;

async function loadDirectory(){
  const list = await api("/api/employees");
  const root = $("employees");
  root.innerHTML = "";
  list.forEach(e => {
    const div = document.createElement("div");
    div.className = "card";
    div.innerHTML = `
      <div class="flex">
        <div>
          <div style="font-weight:700">${escapeHtml(e.fullName)}</div>
          <div class="small">${escapeHtml(e.title)} • ${escapeHtml(e.department)}</div>
        </div>
        <button class="secondary">Open</button>
      </div>`;
    div.querySelector("button").onclick = () => selectEmployee(e.id);
    root.appendChild(div);
  });
}

async function selectEmployee(id){
  selectedEmployeeId = id;
  await loadProfile();
  await loadFeedback();
}

async function loadProfile(){
  if (!selectedEmployeeId) return;
  const data = await api(`/api/employees/${selectedEmployeeId}`);

  const root = $("profile");
  const isFull = ("personalEmail" in data) || ("phone" in data) || ("address" in data);

  if (!isFull) {
    root.innerHTML = `
      <div class="badge">Co-worker view (non-sensitive)</div>
      <div style="margin-top:10px"><b>${escapeHtml(data.fullName)}</b></div>
      <div class="small">${escapeHtml(data.title)} • ${escapeHtml(data.department)}</div>
      <div class="small" style="margin-top:8px">You can still leave feedback below.</div>
    `;
    return;
  }

  root.innerHTML = `
    <div class="badge">Owner/Manager view (editable)</div>
    <div class="row" style="margin-top:10px">
      ${field("Full name", "fullName", data.fullName)}
      ${field("Title", "title", data.title)}
      ${field("Department", "department", data.department)}
      ${field("Personal email", "personalEmail", data.personalEmail || "")}
      ${field("Phone", "phone", data.phone || "")}
      ${field("Address", "address", data.address || "")}
      ${field("Emergency contact", "emergencyContact", data.emergencyContact || "")}
      ${field("Manager employeeId", "managerEmployeeId", data.managerEmployeeId || "")}
    </div>
    <div class="flex" style="margin-top:10px">
      <div class="small">Edit fields and click Save</div>
      <button id="saveProfileBtn">Save</button>
    </div>
    <div id="profileMsg" class="small" style="margin-top:8px"></div>
  `;
  $("saveProfileBtn").onclick = async () => {
    try {
      const body = {
        fullName: val("fullName"),
        title: val("title"),
        department: val("department"),
        personalEmail: val("personalEmail"),
        phone: val("phone"),
        address: val("address"),
        emergencyContact: val("emergencyContact"),
        managerEmployeeId: val("managerEmployeeId"),
      };
      await api(`/api/employees/${selectedEmployeeId}`, { method:"PUT", body: JSON.stringify(body) });
      $("profileMsg").textContent = "Saved.";
      await loadDirectory();
    } catch (e) {
      $("profileMsg").textContent = "Save failed: " + e.message;
      $("profileMsg").style.color = "#ff8a8a";
    }
  };
}

function field(label, id, value){
  return `
    <div>
      <label>${label}</label>
      <input id="${id}" value="${escapeHtml(value)}" />
    </div>
  `;
}
function val(id){ return ($(id)?.value || "").trim(); }

function escapeHtml(s){
  return String(s).replace(/[&<>"']/g, m => ({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[m]));
}

async function loadFeedback(){
  if (!selectedEmployeeId) return;
  const root = $("feedback");

  root.innerHTML = `
    <div>
      <label>Leave feedback (as co-worker)</label>
      <textarea id="fbText" rows="4" placeholder="Write constructive feedback..."></textarea>
      <div class="flex" style="margin-top:8px">
        <label class="small" style="display:flex;gap:8px;align-items:center">
          <input id="fbAi" type="checkbox" style="width:auto" />
          Polish with AI (optional)
        </label>
        <button id="fbSendBtn">Send</button>
      </div>
      <div id="fbMsg" class="small" style="margin-top:8px"></div>
    </div>
    <hr/>
    <div class="small">Feedback list is visible only to owner/manager.</div>
    <div id="fbList"></div>
  `;

  $("fbSendBtn").onclick = async () => {
    try {
      const body = { text: val("fbText"), polishWithAi: $("fbAi").checked };
      const created = await api(`/api/employees/${selectedEmployeeId}/feedback`, { method:"POST", body: JSON.stringify(body) });
      $("fbMsg").textContent = created.polishedText ? "Sent (AI polished)." : "Sent.";
      $("fbText").value = "";
      await tryLoadFeedbackList();
    } catch (e) {
      $("fbMsg").textContent = "Send failed: " + e.message;
      $("fbMsg").style.color = "#ff8a8a";
    }
  };

  await tryLoadFeedbackList();
}

async function tryLoadFeedbackList(){
  const listRoot = $("fbList");
  listRoot.innerHTML = "";
  try {
    const list = await api(`/api/employees/${selectedEmployeeId}/feedback`);
    if (!list.length) {
      listRoot.innerHTML = `<div class="small" style="opacity:.8">No feedback yet.</div>`;
      return;
    }
    list.forEach(f => {
      const div = document.createElement("div");
      div.className = "card";
      div.innerHTML = `
        <div class="small">From userId: ${escapeHtml(f.fromUserId)} • ${new Date(f.createdAt).toLocaleString()}</div>
        <div style="margin-top:8px"><b>Raw:</b> ${escapeHtml(f.rawText)}</div>
        ${f.polishedText ? `<div style="margin-top:8px"><b>Polished:</b> ${escapeHtml(f.polishedText)}</div>` : ``}
      `;
      listRoot.appendChild(div);
    });
  } catch (e) {
    listRoot.innerHTML = `<div class="small" style="opacity:.8">Not authorized to view feedback list.</div>`;
  }
}

async function loadAbsence(){
  const root = $("absence");
  root.innerHTML = `
    <div>
      <div class="row">
        <div><label>From</label><input id="absFrom" type="date"/></div>
        <div><label>To</label><input id="absTo" type="date"/></div>
      </div>
      <div style="margin-top:8px">
        <label>Reason</label>
        <input id="absReason" placeholder="Vacation / medical / etc."/>
      </div>
      <div class="flex" style="margin-top:10px">
        <div class="small">Only works for logged-in employees.</div>
        <button id="absSendBtn">Request</button>
      </div>
      <div id="absMsg" class="small" style="margin-top:8px"></div>
    </div>
    <hr/>
    <div class="flex">
      <div class="small">My requests</div>
      <button id="absRefreshBtn" class="secondary">Refresh</button>
    </div>
    <div id="absList"></div>
  `;

  $("absSendBtn").onclick = async () => {
    try {
      const body = { fromDate: val("absFrom"), toDate: val("absTo"), reason: val("absReason") };
      await api("/api/absences", { method:"POST", body: JSON.stringify(body) });
      $("absMsg").textContent = "Requested.";
      $("absReason").value = "";
      await loadAbsenceList();
    } catch (e) {
      $("absMsg").textContent = "Request failed: " + e.message;
      $("absMsg").style.color = "#ff8a8a";
    }
  };
  $("absRefreshBtn").onclick = loadAbsenceList;

  await loadAbsenceList();
}

async function loadAbsenceList(){
  const listRoot = $("absList");
  listRoot.innerHTML = "";
  try {
    const list = await api("/api/absences/mine");
    if (!list.length) {
      listRoot.innerHTML = `<div class="small" style="opacity:.8">No requests yet.</div>`;
      return;
    }
    list.forEach(a => {
      const div = document.createElement("div");
      div.className = "card";
      div.innerHTML = `
        <div class="flex">
          <div>
            <div><b>${escapeHtml(a.fromDate)}</b> → <b>${escapeHtml(a.toDate)}</b></div>
            <div class="small">${escapeHtml(a.reason)}</div>
          </div>
          <span class="badge">${escapeHtml(a.status)}</span>
        </div>
      `;
      listRoot.appendChild(div);
    });
  } catch {
    listRoot.innerHTML = `<div class="small" style="opacity:.8">Not available.</div>`;
  }
}

async function bootstrap(){
  $("logoutBtn").onclick = () => {
    clearToken();
    $("who").textContent = "";
    setView(false);
  };

  $("loginBtn").onclick = async () => {
    $("loginErr").textContent = "";
    try {
      const body = { username: val("username"), password: val("password") };
      const resp = await api("/api/auth/login", { method:"POST", body: JSON.stringify(body) });
      setToken(resp.token);
      onLoggedIn();
    } catch (e) {
      $("loginErr").textContent = "Login failed: " + e.message;
    }
  };

  $("refreshBtn").onclick = loadDirectory;

  if (getToken()) onLoggedIn();
  else setView(false);
}

async function onLoggedIn(){
  setView(true);
  const claims = parseJwt(getToken()) || {};
  $("who").textContent = claims.sub ? `${claims.sub} (${claims.role || ""})` : "Logged in";
  await loadDirectory();
  selectedEmployeeId = null;
  $("profile").innerHTML = `<div class="small">Select an employee from the directory.</div>`;
  $("feedback").innerHTML = "";
  await loadAbsence();
}

bootstrap();
