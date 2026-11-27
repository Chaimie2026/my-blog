/* ============================================================
   Giscus 留言区
   ------------------------------------------------------------
   启用步骤见 README「留言区（Giscus）」：
   1) 仓库必须是 Public
   2) Settings → Features 勾选 Discussions
   3) 安装 giscus app：https://github.com/apps/giscus
   4) 打开 https://giscus.app 生成配置，把 repoId 与 categoryId 填到下面
   未填写时，页面显示「留言區還沒開通」的占位提示。
   ============================================================ */
(function () {
  "use strict";

  var CONFIG = {
    repo: "Chaimie2026/my-blog",
    repoId: "R_kgDOV-jlQA",
    category: "Announcements",
    categoryId: "DIC_kwDOV-jlQM4DMIIG",
    mapping: "pathname",
    strict: "0",
    reactionsEnabled: "1",
    emitMetadata: "0",
    inputPosition: "top"
  };

  var LANG_MAP = { "zh-Hant": "zh-TW", "zh-Hans": "zh-CN", en: "en" };

  function currentLang() {
    try {
      var saved = localStorage.getItem("site-lang");
      if (saved && LANG_MAP[saved]) return saved;
    } catch (e) {}
    return "zh-Hant";
  }

  function currentTheme() {
    return document.documentElement.getAttribute("data-theme") === "light"
      ? "light"
      : "dark";
  }

  function showPlaceholder(host) {
    var box = document.createElement("div");
    box.className = "giscus-placeholder";
    box.innerHTML =
      '<p class="giscus-placeholder__title" data-i18n="comments.pendingTitle">留言板尚未啟用</p>' +
      '<p data-i18n="comments.pendingBody">留言由 Giscus 提供，不需要申請任何 API 或金鑰。站長完成下面幾步後，這裡會直接出現「使用 GitHub 登入留言」的按鈕。</p>' +
      "<ol>" +
      '<li data-i18n="comments.step1">建立公開倉庫 Chaimie2026/my-blog</li>' +
      '<li data-i18n="comments.step2">在倉庫 Settings → Features 勾選 Discussions</li>' +
      '<li data-i18n="comments.step3">安裝 giscus app：github.com/apps/giscus</li>' +
      '<li data-i18n="comments.step4">到 giscus.app 取得 repoId 與 categoryId，填入 assets/js/comments.js 後重新上傳</li>' +
      "</ol>" +
      '<p class="giscus-placeholder__note" data-i18n="comments.pendingNote">想現在聊？可以到 Discord 社群或 QQ 群 1121370697 找我。</p>';
    host.appendChild(box);
  }

  function mount() {
    var host = document.getElementById("giscus-host");
    if (!host) return;

    if (!CONFIG.repoId || !CONFIG.categoryId) {
      showPlaceholder(host);
      return;
    }

    /* 本機以 file:// 打開時，Giscus 會因來源不符而載入失敗，先給出明確提示 */
    if (location.protocol === "file:") {
      var local = document.createElement("div");
      local.className = "giscus-placeholder";
      local.innerHTML =
        '<p data-i18n="comments.localOnly">留言板需要在已發佈的網站上才會載入；目前是用本機檔案開啟，所以看不到留言框。網站上線後，這裡會出現 GitHub 登入與留言按鈕。</p>';
      host.appendChild(local);
      return;
    }

    var script = document.createElement("script");
    script.src = "https://giscus.app/client.js";
    script.async = true;
    script.crossOrigin = "anonymous";
    script.setAttribute("data-repo", CONFIG.repo);
    script.setAttribute("data-repo-id", CONFIG.repoId);
    script.setAttribute("data-category", CONFIG.category);
    script.setAttribute("data-category-id", CONFIG.categoryId);
    script.setAttribute("data-mapping", CONFIG.mapping);
    script.setAttribute("data-strict", CONFIG.strict);
    script.setAttribute("data-reactions-enabled", CONFIG.reactionsEnabled);
    script.setAttribute("data-emit-metadata", CONFIG.emitMetadata);
    script.setAttribute("data-input-position", CONFIG.inputPosition);
    script.setAttribute("data-theme", currentTheme());
    script.setAttribute("data-lang", LANG_MAP[currentLang()]);
    host.appendChild(script);

    /* 站内明暗切换时，同步 Giscus 的主题 */
    new MutationObserver(function () {
      var iframe = document.querySelector("iframe.giscus-frame");
      if (!iframe || !iframe.contentWindow) return;
      iframe.contentWindow.postMessage(
        { giscus: { setConfig: { theme: currentTheme() } } },
        "https://giscus.app"
      );
    }).observe(document.documentElement, {
      attributes: true,
      attributeFilter: ["data-theme"]
    });
  }

  mount();
})();
