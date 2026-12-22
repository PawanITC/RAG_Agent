// RAG & AI Agents course - progressive enhancement only. Every page works without JavaScript.
(function () {
  "use strict";

  var TRACK_KEY = "rag-course-track";   // "both" | "python" | "java"
  var LANG_KEY = "rag-course-lang";     // preferred code tab

  function store(key, value) {
    try { localStorage.setItem(key, value); } catch (e) { /* private mode */ }
  }
  function load(key, fallback) {
    try { return localStorage.getItem(key) || fallback; } catch (e) { return fallback; }
  }

  // ---- code tabs: <div class="code-tabs"> with buttons[data-lang] and .tab-panel[data-lang]
  function selectTab(container, lang) {
    var buttons = container.querySelectorAll(".tab-buttons button");
    var panels = container.querySelectorAll(".tab-panel");
    var found = false;
    buttons.forEach(function (b) { if (b.dataset.lang === lang) { found = true; } });
    if (!found && buttons.length) { lang = buttons[0].dataset.lang; }
    buttons.forEach(function (b) { b.setAttribute("aria-selected", String(b.dataset.lang === lang)); });
    panels.forEach(function (p) { p.classList.toggle("active", p.dataset.lang === lang); });
  }
  function selectAllTabs(lang) {
    document.querySelectorAll(".code-tabs").forEach(function (c) { selectTab(c, lang); });
  }

  // ---- track toggle: shows Python, Java or both tracks
  function applyTrack(track) {
    document.body.dataset.track = track;
    document.querySelectorAll(".track-toggle button").forEach(function (b) {
      b.setAttribute("aria-pressed", String(b.dataset.track === track));
    });
    if (track === "python" || track === "java") { selectAllTabs(track); }
  }

  document.addEventListener("DOMContentLoaded", function () {
    // Tabs
    document.querySelectorAll(".code-tabs").forEach(function (container) {
      container.querySelector(".tab-buttons").setAttribute("role", "tablist");
      container.querySelectorAll(".tab-buttons button").forEach(function (button) {
        button.setAttribute("role", "tab");
        button.type = "button";
        button.addEventListener("click", function () {
          store(LANG_KEY, button.dataset.lang);
          if (button.dataset.lang === "python" || button.dataset.lang === "java") {
            selectAllTabs(button.dataset.lang);
          } else {
            selectTab(container, button.dataset.lang);
          }
        });
      });
    });
    selectAllTabs(load(LANG_KEY, "python"));

    // Track toggle
    document.querySelectorAll(".track-toggle button").forEach(function (button) {
      button.type = "button";
      button.addEventListener("click", function () {
        store(TRACK_KEY, button.dataset.track);
        applyTrack(button.dataset.track);
      });
    });
    applyTrack(load(TRACK_KEY, "both"));

    // Copy buttons on code blocks
    document.querySelectorAll("pre").forEach(function (pre) {
      if (!navigator.clipboard) { return; }
      var button = document.createElement("button");
      button.className = "copy-button";
      button.type = "button";
      button.textContent = "Copy";
      button.addEventListener("click", function () {
        // Annotations (.note) explain formats that have no comment syntax, such as JSON or
        // command output; strip them (and lines left empty) so the copied text stays valid.
        var full = pre.cloneNode(true);
        full.querySelectorAll(".copy-button").forEach(function (n) { n.remove(); });
        var bare = full.cloneNode(true);
        bare.querySelectorAll(".note").forEach(function (n) { n.remove(); });
        var before = full.textContent.split("\n");
        var text = bare.textContent.split("\n")
          .map(function (line) { return line.replace(/\s+$/, ""); })
          .filter(function (line, i) { return line !== "" || before[i].trim() === ""; })
          .join("\n");
        navigator.clipboard.writeText(text).then(function () {
          button.textContent = "Copied";
          setTimeout(function () { button.textContent = "Copy"; }, 1500);
        });
      });
      pre.appendChild(button);
    });

    // Heading anchors
    document.querySelectorAll(".content h2[id], .content h3[id]").forEach(function (h) {
      var a = document.createElement("a");
      a.className = "anchor";
      a.href = "#" + h.id;
      a.setAttribute("aria-label", "Link to this section");
      a.textContent = "#";
      h.appendChild(a);
    });

    // Mobile navigation
    var menu = document.querySelector(".menu-button");
    if (menu) {
      menu.addEventListener("click", function () {
        var open = document.body.classList.toggle("nav-open");
        menu.setAttribute("aria-expanded", String(open));
      });
    }
  });
})();
