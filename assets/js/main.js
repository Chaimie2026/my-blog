/* ============================================================
   柴米 Chaimie — 交互脚本
   多语言切换 / 明暗主题 / 移动端菜单 / 搜索与标签筛选 /
   滚动动效 / 阅读进度 / 代码复制
   ============================================================ */
(function () {
  "use strict";

  var root = document.documentElement;
  var THEME_KEY = "site-theme";
  var LANG_KEY = "site-lang";
  var LANGS = ["zh-Hant", "zh-Hans", "en"];
  var DEFAULT_LANG = "zh-Hant";
  var currentLang = DEFAULT_LANG;

  /* ---------- 主题 ---------- */
  function applyTheme(theme) {
    root.setAttribute("data-theme", theme);
    try {
      localStorage.setItem(THEME_KEY, theme);
    } catch (e) {}
    var meta = document.querySelector('meta[name="theme-color"]');
    if (meta) meta.setAttribute("content", theme === "dark" ? "#0b0d12" : "#f6f7f9");
  }

  function initTheme() {
    var saved = null;
    try {
      saved = localStorage.getItem(THEME_KEY);
    } catch (e) {}
    if (saved === "dark" || saved === "light") {
      applyTheme(saved);
    } else {
      /* 站点默认深色，更贴近游戏社区的氛围 */
      applyTheme("dark");
    }

    var btn = document.querySelector("[data-theme-toggle]");
    if (btn) {
      btn.addEventListener("click", function () {
        applyTheme(root.getAttribute("data-theme") === "dark" ? "light" : "dark");
      });
    }
  }

  initTheme();

  /* ---------- 多语言 ---------- */
  function getSavedLang() {
    try {
      var saved = localStorage.getItem(LANG_KEY);
      if (LANGS.indexOf(saved) !== -1) return saved;
    } catch (e) {}
    return DEFAULT_LANG;
  }

  function dictFor(lang) {
    return (window.SITE_I18N && window.SITE_I18N[lang]) || {};
  }

  function t(key, fallback) {
    var dict = dictFor(currentLang);
    return typeof dict[key] === "string" ? dict[key] : fallback;
  }

  /* 供其他脚本取当前语言文案 */
  window.siteT = t;

  function applyLang(lang, persist) {
    if (LANGS.indexOf(lang) === -1) lang = DEFAULT_LANG;
    currentLang = lang;
    var dict = dictFor(lang);

    root.setAttribute("lang", lang);
    root.setAttribute("data-lang", lang);

    document.querySelectorAll("[data-i18n]").forEach(function (el) {
      var key = el.getAttribute("data-i18n");
      if (el.__i18nDefault === undefined) el.__i18nDefault = el.textContent;
      var val = dict[key];
      el.textContent = typeof val === "string" ? val : el.__i18nDefault;
    });

    document.querySelectorAll("[data-i18n-html]").forEach(function (el) {
      var key = el.getAttribute("data-i18n-html");
      if (el.__i18nDefault === undefined) el.__i18nDefault = el.innerHTML;
      var val = dict[key];
      el.innerHTML = typeof val === "string" ? val : el.__i18nDefault;
    });

    document.querySelectorAll("[data-i18n-ph]").forEach(function (el) {
      var key = el.getAttribute("data-i18n-ph");
      if (el.__i18nDefaultPh === undefined) el.__i18nDefaultPh = el.getAttribute("placeholder") || "";
      var val = dict[key];
      el.setAttribute("placeholder", typeof val === "string" ? val : el.__i18nDefaultPh);
    });

    document.querySelectorAll("[data-i18n-content]").forEach(function (el) {
      var key = el.getAttribute("data-i18n-content");
      var val = dict[key];
      if (typeof val === "string") el.setAttribute("content", val);
    });

    document.querySelectorAll("[data-lang-btn]").forEach(function (btn) {
      btn.setAttribute(
        "aria-pressed",
        btn.getAttribute("data-lang-btn") === lang ? "true" : "false"
      );
    });

    if (persist) {
      try {
        localStorage.setItem(LANG_KEY, lang);
      } catch (e) {}
    }

    document.dispatchEvent(
      new CustomEvent("site:lang", { detail: { lang: lang } })
    );

    if (typeof window.__refreshFilters === "function") window.__refreshFilters();
  }

  function initLang() {
    applyLang(getSavedLang(), false);
    document.querySelectorAll("[data-lang-btn]").forEach(function (btn) {
      btn.addEventListener("click", function () {
        applyLang(btn.getAttribute("data-lang-btn"), true);
      });
    });
  }

  /* 为「文章 / 社区」生成悬停预览浮层 */
  function buildNavPreviews() {
    var configs = {
      "#posts": {
        titleKey: "preview.posts",
        items: ["card1.title", "card2.title", "card3.title"]
      },
      "#community": {
        titleKey: "preview.community",
        items: [
          "community.discord",
          "community.steam",
          "contact.qqgroup",
          "community.video"
        ]
      }
    };

    document.querySelectorAll(".site-nav a").forEach(function (link) {
      var href = link.getAttribute("href") || "";
      var hashIndex = href.indexOf("#");
      if (hashIndex < 0) return;
      var cfg = configs[href.slice(hashIndex)];
      if (!cfg) return;

      var box = document.createElement("div");
      box.className = "nav-preview";

      /* 取页面上同 key 的现有文案作为默认值，避免生成后为空 */
      var defaultText = function (key) {
        var el = document.querySelector('[data-i18n="' + key + '"]');
        return el ? el.textContent : window.siteT(key, "");
      };

      var title = document.createElement("p");
      title.className = "nav-preview__title";
      title.textContent = window.siteT(cfg.titleKey, "");
      title.setAttribute("data-i18n", cfg.titleKey);
      box.appendChild(title);

      var list = document.createElement("ul");
      cfg.items.forEach(function (key) {
        var li = document.createElement("li");
        var span = document.createElement("span");
        span.textContent = defaultText(key);
        span.setAttribute("data-i18n", key);
        li.appendChild(span);
        list.appendChild(li);
      });
      box.appendChild(list);

      /* 用外层容器包住链接与浮层：切换语言时只重写链接文字，不会清掉浮层 */
      var wrap = document.createElement("div");
      wrap.className = "nav-item";
      link.parentNode.insertBefore(wrap, link);
      wrap.appendChild(link);
      wrap.appendChild(box);
    });
  }

  document.addEventListener("DOMContentLoaded", function () {
    buildNavPreviews();
    initLang();

    /* ---------- 移动端导航 ---------- */
    var navToggle = document.querySelector("[data-nav-toggle]");
    var nav = document.querySelector(".site-nav");
    if (navToggle && nav) {
      navToggle.addEventListener("click", function () {
        var open = nav.classList.toggle("is-open");
        navToggle.setAttribute("aria-expanded", open ? "true" : "false");
      });
      nav.addEventListener("click", function (e) {
        if (e.target.tagName === "A") nav.classList.remove("is-open");
      });
    }

    /* ---------- 页内锚点：平滑滚动到对应区块 ---------- */
    document.querySelectorAll('a[href*="#"]').forEach(function (link) {
      if (link.classList.contains("skip-link")) return;
      var href = link.getAttribute("href") || "";
      var hashIndex = href.indexOf("#");
      if (hashIndex < 0) return;
      var hash = href.slice(hashIndex);
      if (hash.length < 2) return;
      var target = document.querySelector(hash);
      if (!target) return;
      link.addEventListener("click", function (e) {
        e.preventDefault();
        var header = document.querySelector(".site-header");
        var offset = (header ? header.offsetHeight : 0) + 16;
        var top = target.getBoundingClientRect().top + window.scrollY - offset;
        window.scrollTo({ top: Math.max(0, top), behavior: "smooth" });
        if (history.replaceState) history.replaceState(null, "", hash);
      });
    });

    /* ---------- 入场动画 ---------- */
    var reveals = document.querySelectorAll(".reveal");
    if (reveals.length) {
      if ("IntersectionObserver" in window) {
        var io = new IntersectionObserver(
          function (entries) {
            entries.forEach(function (entry) {
              if (entry.isIntersecting) {
                entry.target.classList.add("is-in");
                io.unobserve(entry.target);
              }
            });
          },
          { threshold: 0.08, rootMargin: "0px 0px -40px 0px" }
        );
        reveals.forEach(function (el) {
          io.observe(el);
        });
      } else {
        reveals.forEach(function (el) {
          el.classList.add("is-in");
        });
      }
      /* 保底：即使观察器未触发，也不让内容一直隐藏 */
      setTimeout(function () {
        reveals.forEach(function (el) {
          el.classList.add("is-in");
        });
      }, 1800);
    }

    /* ---------- 首页搜索 + 标签筛选 ---------- */
    var grid = document.querySelector("[data-post-grid]");
    if (grid) {
      var cards = Array.prototype.slice.call(grid.querySelectorAll(".post-card"));
      var searchInput = document.querySelector("[data-search-input]");
      var tagChips = Array.prototype.slice.call(
        document.querySelectorAll("[data-tag-filter]")
      );
      var countEl = document.querySelector("[data-post-count]");
      var empty = document.querySelector("[data-empty-state]");
      var activeTag = "全部";

      var applyFilter = function () {
        var q = (searchInput ? searchInput.value : "").trim().toLowerCase();
        var visible = 0;

        cards.forEach(function (card) {
          var text = (
            card.getAttribute("data-search") || card.textContent || ""
          ).toLowerCase();
          var tags = (card.getAttribute("data-tags") || "").split("|");
          var matchText = !q || text.indexOf(q) !== -1;
          var matchTag = activeTag === "全部" || tags.indexOf(activeTag) !== -1;
          var show = matchText && matchTag;
          card.classList.toggle("is-hidden", !show);
          if (show) visible++;
        });

        if (countEl) {
          countEl.textContent = visible + window.siteT("posts.unit", " 篇");
        }
        if (empty) {
          empty.classList.toggle("is-visible", visible === 0);
        }
      };

      window.__refreshFilters = applyFilter;

      if (searchInput) {
        searchInput.addEventListener("input", applyFilter);
      }

      tagChips.forEach(function (chip) {
        chip.addEventListener("click", function () {
          tagChips.forEach(function (c) {
            c.classList.remove("is-active");
          });
          chip.classList.add("is-active");
          activeTag = chip.getAttribute("data-tag-filter");
          applyFilter();
        });
      });

      applyFilter();
    }

    /* ---------- 阅读进度 ---------- */
    var bar = document.querySelector("[data-reading-progress]");
    if (bar) {
      var updateProgress = function () {
        var scrollTop = window.scrollY;
        var docHeight =
          document.documentElement.scrollHeight - window.innerHeight;
        var pct = docHeight > 0 ? (scrollTop / docHeight) * 100 : 0;
        bar.style.width = Math.min(100, Math.max(0, pct)) + "%";
      };
      window.addEventListener("scroll", updateProgress, { passive: true });
      window.addEventListener("resize", updateProgress);
      updateProgress();
    }

    /* ---------- 点击复制邮箱地址 ---------- */
    document.querySelectorAll("[data-copy-mail]").forEach(function (btn) {
      var addr = btn.getAttribute("data-copy-mail");
      var copyTimer = null;

      var showCopied = function () {
        btn.classList.add("is-copied");
        if (copyTimer) clearTimeout(copyTimer);
        copyTimer = setTimeout(function () {
          btn.classList.remove("is-copied");
        }, 1800);
      };

      var fallbackCopy = function () {
        var ta = document.createElement("textarea");
        ta.value = addr;
        document.body.appendChild(ta);
        ta.select();
        try {
          document.execCommand("copy");
          showCopied();
        } catch (e) {}
        document.body.removeChild(ta);
      };

      btn.addEventListener("click", function () {
        if (navigator.clipboard && navigator.clipboard.writeText) {
          navigator.clipboard.writeText(addr).then(showCopied, fallbackCopy);
        } else {
          fallbackCopy();
        }
      });
    });

    /* ---------- 点击复制纯文本（例如 QQ 群号） ---------- */
    document.querySelectorAll("[data-copy-text]").forEach(function (btn) {
      var text = btn.getAttribute("data-copy-text");
      var label = btn.querySelector("[data-copy-label]");
      var labelKey = label ? label.getAttribute("data-i18n") : null;
      var defaultLabel = label ? label.textContent : "";
      var timer = null;

      var showCopied = function () {
        btn.classList.add("is-copied");
        if (label) label.textContent = window.siteT("contact.copied", "已複製");
        if (timer) clearTimeout(timer);
        timer = setTimeout(function () {
          btn.classList.remove("is-copied");
          if (label) {
            label.textContent = labelKey
              ? window.siteT(labelKey, defaultLabel)
              : defaultLabel;
          }
        }, 1600);
      };

      var fallbackCopy = function () {
        var ta = document.createElement("textarea");
        ta.value = text;
        document.body.appendChild(ta);
        ta.select();
        try {
          document.execCommand("copy");
          showCopied();
        } catch (e) {}
        document.body.removeChild(ta);
      };

      btn.addEventListener("click", function () {
        if (navigator.clipboard && navigator.clipboard.writeText) {
          navigator.clipboard.writeText(text).then(showCopied, fallbackCopy);
        } else {
          fallbackCopy();
        }
      });
    });

    /* ---------- 代码块复制 ---------- */
    document.querySelectorAll(".prose pre").forEach(function (pre) {
      var btn = document.createElement("button");
      btn.className = "copy-btn";
      btn.type = "button";
      btn.setAttribute("data-copy-label", "1");
      btn.textContent = window.siteT("code.copy", "複製");
      btn.addEventListener("click", function () {
        var code = pre.querySelector("code");
        var text = code ? code.innerText : pre.innerText;
        var done = function () {
          btn.textContent = window.siteT("code.copied", "已複製");
          setTimeout(function () {
            btn.textContent = window.siteT("code.copy", "複製");
          }, 1600);
        };
        if (navigator.clipboard && navigator.clipboard.writeText) {
          navigator.clipboard.writeText(text).then(done, function () {});
        } else {
          var ta = document.createElement("textarea");
          ta.value = text;
          document.body.appendChild(ta);
          ta.select();
          try {
            document.execCommand("copy");
            done();
          } catch (e) {}
          document.body.removeChild(ta);
        }
      });
      pre.appendChild(btn);
    });

    /* ---------- 登录 / 留言同意弹窗 ---------- */
    var modalEl = null;
    var modalView = "consent";
    var modalNavigate = false;

    var siteBase = function () {
      var s = document.querySelector('script[src$="main.js"]');
      var src = s ? s.getAttribute("src") : "assets/js/main.js";
      return src.replace(/assets\/js\/main\.js.*$/, "");
    };

    var esc = function (str) {
      return String(str || "")
        .replace(/&/g, "&amp;")
        .replace(/</g, "&lt;")
        .replace(/>/g, "&gt;");
    };

    var hasConsent = function () {
      try {
        return localStorage.getItem("site-consent") === "1";
      } catch (e) {
        return false;
      }
    };

    var loadPrivacy = function (cb) {
      if (window.SITE_PRIVACY) {
        cb();
        return;
      }
      var s = document.createElement("script");
      s.src = siteBase() + "assets/js/privacy.js";
      s.onload = cb;
      s.onerror = cb;
      document.head.appendChild(s);
    };

    var privacyData = function () {
      var all = window.SITE_PRIVACY || {};
      return all[currentLang] || all["zh-Hant"] || { sections: [] };
    };

    var buildModal = function () {
      var wrap = document.createElement("div");
      wrap.className = "modal";
      wrap.setAttribute("hidden", "");
      wrap.innerHTML =
        '<div class="modal__backdrop" data-consent-close></div>' +
        '<div class="modal__dialog" role="dialog" aria-modal="true" aria-labelledby="consent-title">' +
        '<button class="modal__close" type="button" data-consent-close aria-label="Close">&times;</button>' +
        '<div class="modal__body"></div>' +
        '<div class="modal__footer"></div>' +
        "</div>";
      document.body.appendChild(wrap);

      wrap.addEventListener("click", function (e) {
        if (e.target.closest("[data-consent-close]")) {
          closeModal();
        } else if (e.target.closest("[data-consent-privacy]")) {
          modalView = "privacy";
          renderPrivacy();
        } else if (e.target.closest("[data-consent-back]")) {
          modalView = "consent";
          renderConsent();
        } else if (e.target.closest("[data-consent-ok]")) {
          acceptConsent();
        }
      });

      wrap.addEventListener("change", function (e) {
        if (e.target.matches("[data-consent-check]")) {
          var ok = wrap.querySelector("[data-consent-ok]");
          if (ok) ok.disabled = !e.target.checked;
        }
      });

      return wrap;
    };

    var renderConsent = function () {
      var body = modalEl.querySelector(".modal__body");
      var footer = modalEl.querySelector(".modal__footer");
      body.innerHTML =
        '<p class="modal__eyebrow">GitHub</p>' +
        '<h2 class="modal__title" id="consent-title"></h2>' +
        '<p class="modal__text"></p>' +
        '<label class="modal__check">' +
        '<input type="checkbox" data-consent-check>' +
        '<span data-consent-agree></span>' +
        '<button class="modal__link" type="button" data-consent-privacy></button>' +
        "</label>" +
        '<p class="modal__note"></p>';

      footer.innerHTML =
        '<button class="btn btn--ghost" type="button" data-consent-close></button>' +
        '<button class="btn" type="button" data-consent-ok disabled></button>';

      body.querySelector(".modal__title").textContent = t("consent.title", "留言前請先確認");
      body.querySelector(".modal__text").textContent = t("consent.body", "");
      body.querySelector("[data-consent-agree]").textContent = t("consent.agree", "我已閱讀並同意");
      body.querySelector("[data-consent-privacy]").textContent = t("consent.privacy", "隱私政策");
      body.querySelector(".modal__note").textContent = t("consent.note", "");
      footer.querySelector("[data-consent-close]").textContent = t("consent.cancel", "取消");
      footer.querySelector("[data-consent-ok]").textContent = t("consent.continue", "同意並繼續");

      if (hasConsent()) {
        var box = body.querySelector("[data-consent-check]");
        var ok = footer.querySelector("[data-consent-ok]");
        if (box) box.checked = true;
        if (ok) ok.disabled = false;
      }
    };

    var renderPrivacy = function () {
      loadPrivacy(function () {
        var data = privacyData();
        var body = modalEl.querySelector(".modal__body");
        var footer = modalEl.querySelector(".modal__footer");
        var sections = (data.sections || [])
          .map(function (s) {
            return "<section><h3>" + esc(s.h) + "</h3><p>" + esc(s.p) + "</p></section>";
          })
          .join("");

        body.innerHTML =
          '<p class="modal__eyebrow">' + esc(t("consent.privacyTitle", "隱私政策")) + "</p>" +
          '<h2 class="modal__title" id="consent-title">' + esc(data.title) + "</h2>" +
          '<p class="modal__meta">' + esc(data.updated) + "</p>" +
          '<p class="modal__text">' + esc(data.intro) + "</p>" +
          '<div class="modal__scroll">' + sections + "</div>";

        footer.innerHTML =
          '<button class="btn btn--ghost" type="button" data-consent-close></button>' +
          '<button class="btn" type="button" data-consent-back></button>';
        footer.querySelector("[data-consent-close]").textContent = t("consent.close", "關閉");
        footer.querySelector("[data-consent-back]").textContent = t("consent.back", "返回");

        body.scrollTop = 0;
      });
    };

    var openModal = function (view, navigate) {
      if (!modalEl) modalEl = buildModal();
      modalView = view || "consent";
      modalNavigate = !!navigate;
      modalEl.removeAttribute("hidden");
      document.body.classList.add("is-modal-open");
      if (modalView === "privacy") {
        renderPrivacy();
      } else {
        renderConsent();
      }
      var focusTarget = modalEl.querySelector("[data-consent-check]") || modalEl.querySelector(".modal__close");
      if (focusTarget) focusTarget.focus();
    };

    var closeModal = function () {
      if (!modalEl) return;
      if (!hasConsent()) {
        try {
          sessionStorage.setItem("site-consent-dismissed", "1");
        } catch (e) {}
      }
      modalEl.setAttribute("hidden", "");
      document.body.classList.remove("is-modal-open");
    };

    var acceptConsent = function () {
      try {
        localStorage.setItem("site-consent", "1");
      } catch (e) {}
      closeModal();
      if (!modalNavigate) return;
      var target = document.getElementById("comments");
      if (target) {
        var header = document.querySelector(".site-header");
        var offset = (header ? header.offsetHeight : 0) + 16;
        window.scrollTo({
          top: Math.max(0, target.getBoundingClientRect().top + window.scrollY - offset),
          behavior: "smooth"
        });
      } else {
        location.href = siteBase() + "comments.html";
      }
    };

    /* 触发按钮用事件委托：点「使用 GitHub 登入留言」时弹窗，同意后前往留言板 */
    document.addEventListener("click", function (e) {
      var trigger = e.target.closest("[data-consent-open]");
      if (!trigger) return;
      e.preventDefault();
      openModal("consent", true);
    });

    /* 进入网页即弹出同意弹窗（已同意过则不再打扰） */
    var consentDismissed = false;
    try {
      consentDismissed = sessionStorage.getItem("site-consent-dismissed") === "1";
    } catch (e) {}
    if (!hasConsent() && !consentDismissed) {
      setTimeout(function () {
        openModal("consent", false);
      }, 220);
    }

    /* 直接打开带 #comments 的链接时，跳到留言区并避开吸顶页头 */
    if (location.hash && location.hash.length > 1) {
      var hashTarget = null;
      try {
        hashTarget = document.querySelector(location.hash);
      } catch (e) {}
      if (hashTarget) {
        setTimeout(function () {
          var header = document.querySelector(".site-header");
          var offset = (header ? header.offsetHeight : 0) + 16;
          window.scrollTo({
            top: Math.max(0, hashTarget.getBoundingClientRect().top + window.scrollY - offset)
          });
        }, 80);
      }
    }

    document.addEventListener("keydown", function (e) {
      if (e.key === "Escape" && modalEl && !modalEl.hasAttribute("hidden")) {
        if (modalView === "privacy") {
          modalView = "consent";
          renderConsent();
        } else {
          closeModal();
        }
      }
    });

    document.addEventListener("site:lang", function () {
      if (!modalEl || modalEl.hasAttribute("hidden")) return;
      if (modalView === "privacy") {
        renderPrivacy();
      } else {
        renderConsent();
      }
    });
  });
})();
