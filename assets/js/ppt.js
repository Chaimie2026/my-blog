(function () {
  "use strict";

  var TOTAL = 24;
  /* 依 ppt.js 自身位置推算 assets/ppt/，让语言子目录的页面也能共用同一份脚本 */
  var scriptEl = document.currentScript;
  var scriptUrl = (scriptEl && scriptEl.src) || location.href;
  var BASE = new URL("../ppt/slide-", scriptUrl).href;

  var viewer = document.querySelector("[data-ppt-viewer]");
  if (!viewer) return;

  var img = viewer.querySelector("[data-ppt-image]");
  var stage = viewer.querySelector("[data-ppt-stage]");
  var prevBtn = viewer.querySelector("[data-ppt-prev]");
  var nextBtn = viewer.querySelector("[data-ppt-next]");
  var counter = viewer.querySelector("[data-ppt-counter]");
  var thumbsBox = viewer.querySelector("[data-ppt-thumbs]");
  var thumbs = [];
  var current = 0;

  function pad(n) {
    return (n < 10 ? "0" : "") + n;
  }

  /* 依頁面語言產生投影片替代文字與縮圖標籤 */
  function pageLang() {
    var lang = document.documentElement.getAttribute("lang") || "zh-Hant";
    if (lang === "en") return "en";
    if (lang === "zh-Hans") return "zh-Hans";
    return "zh-Hant";
  }

  function slideAlt(n) {
    var lang = pageLang();
    if (lang === "en") return "Slide " + n;
    return "第 " + n + (lang === "zh-Hans" ? " 页" : " 頁");
  }

  function srcFor(i) {
    return BASE + pad(i + 1) + ".png";
  }

  function buildThumbs() {
    for (var i = 0; i < TOTAL; i++) {
      var btn = document.createElement("button");
      btn.type = "button";
      btn.className = "ppt-thumb";
      btn.setAttribute("aria-label", slideAlt(i + 1));
      var thumbImg = document.createElement("img");
      thumbImg.src = srcFor(i);
      thumbImg.alt = "";
      thumbImg.loading = "lazy";
      btn.appendChild(thumbImg);
      btn.addEventListener("click", makeGo(i));
      thumbsBox.appendChild(btn);
    }
  }

  function makeGo(n) {
    return function () {
      go(n);
    };
  }

  function go(n) {
    var target = Math.max(0, Math.min(TOTAL - 1, n));
    current = target;
    img.src = srcFor(target);
    img.alt = slideAlt(target + 1);
    counter.textContent = (target + 1) + " / " + TOTAL;
    prevBtn.disabled = target === 0;
    nextBtn.disabled = target === TOTAL - 1;

    thumbs.forEach(function (btn, i) {
      var active = i === target;
      btn.classList.toggle("is-active", active);
      if (active) btn.setAttribute("aria-current", "true");
      else btn.removeAttribute("aria-current");
    });

    if (thumbs[target] && thumbs[target].scrollIntoView) {
      thumbs[target].scrollIntoView({ block: "nearest", inline: "center", behavior: "smooth" });
    }

    [target - 1, target + 1].forEach(function (i) {
      if (i >= 0 && i < TOTAL) {
        var preload = new Image();
        preload.src = srcFor(i);
      }
    });
  }

  buildThumbs();
  thumbs = Array.prototype.slice.call(thumbsBox.children);

  prevBtn.addEventListener("click", function () {
    go(current - 1);
  });
  nextBtn.addEventListener("click", function () {
    go(current + 1);
  });

  document.addEventListener("keydown", function (e) {
    if (e.altKey || e.ctrlKey || e.metaKey) return;
    var tag = (e.target && e.target.tagName) || "";
    if (tag === "INPUT" || tag === "TEXTAREA") return;
    if (e.key === "ArrowLeft") {
      e.preventDefault();
      go(current - 1);
    } else if (e.key === "ArrowRight") {
      e.preventDefault();
      go(current + 1);
    }
  });

  var startX = null;
  stage.addEventListener(
    "touchstart",
    function (e) {
      startX = e.touches[0].clientX;
    },
    { passive: true }
  );
  stage.addEventListener(
    "touchend",
    function (e) {
      if (startX === null) return;
      var dx = e.changedTouches[0].clientX - startX;
      if (Math.abs(dx) > 40) {
        if (dx < 0) go(current + 1);
        else go(current - 1);
      }
      startX = null;
    },
    { passive: true }
  );

  go(0);
})();
