/* Privacy gate for software / source downloads. */
(function () {
  "use strict";

  var modal = null;

  function initDownloads() {
  var release = window.CHAIMIE_RELEASE;
  if (release) {
    var versionNodes = document.querySelectorAll("[data-release-version]");
    for (var i = 0; i < versionNodes.length; i++) {
      versionNodes[i].textContent = release.version || "";
    }
    var assets = {
      installer: release.installer,
      "web-source": release.webSource,
      "app-source": release.appSource
    };
    var assetNodes = document.querySelectorAll("[data-release-asset]");
    for (var j = 0; j < assetNodes.length; j++) {
      var url = assets[assetNodes[j].getAttribute("data-release-asset")];
      if (url) {
        assetNodes[j].setAttribute("data-download", url);
        assetNodes[j].setAttribute("href", url);
      }
    }
  }

  var links = document.querySelectorAll("[data-download]");
  if (!links.length || modal) return;

  var lang = (document.documentElement.lang || "zh-Hant").toLowerCase();
  var copy = lang.indexOf("en") === 0
    ? {
        eyebrow: "PRIVACY FIRST",
        title: "Read the Privacy Policy before downloading",
        body: "The desktop app does not collect, upload, or sell your personal data. It contacts GitHub only to check for updates, download a trimmed runtime after your consent, or download and run an update installer after your confirmation; those requests expose your IP address and may include the app version. By downloading, you confirm that you are aware of the Privacy Policy; on first launch you will still need to tick your agreement.",
        file: "File: ",
        cancel: "Cancel",
        confirm: "Download",
        policy: "Open the Privacy Policy"
      }
    : lang === "zh-hans"
      ? {
          eyebrow: "PRIVACY FIRST",
          title: "下载前请阅读隐私政策",
          body: "这个软件不会收集、上传或出售你的个人数据；只在检查更新、在你同意后下载精简运行时，或在你确认后下载并执行更新安装包时访问 GitHub。这些请求会让对方看到你的 IP 地址，并可能附带应用版本。下载即表示你已知悉《隐私政策》；首次启动时仍需勾选同意才能继续。",
          file: "文件：",
          cancel: "取消",
          confirm: "下载",
          policy: "查看《隐私政策》"
        }
      : {
          eyebrow: "PRIVACY FIRST",
          title: "下載前請閱讀隱私政策",
          body: "這個軟體不會收集、上傳或出售你的個人資料；只在檢查更新、在你同意後下載精簡執行環境，或在你確認後下載並執行更新安裝包時連線 GitHub。這些請求會讓對方看到你的 IP 位址，並可能附帶應用程式版本。下載即表示你已知悉《隱私政策》；首次啟動時仍需勾選同意才能繼續。",
          file: "檔案：",
          cancel: "取消",
          confirm: "下載",
          policy: "查看《隱私政策》"
        };

  var modalEl = document.createElement("div");
  modal = modalEl;
  modal.className = "download-modal";
  modal.hidden = true;
  modal.innerHTML =
    '<div class="download-modal__dialog" role="dialog" aria-modal="true" aria-labelledby="download-modal-title">' +
      '<p class="download-modal__eyebrow"></p>' +
      '<h2 id="download-modal-title"></h2>' +
      '<p class="download-modal__body"></p>' +
      '<p class="download-modal__file"></p>' +
      '<p><a class="download-modal__policy" target="_blank" rel="noopener"></a></p>' +
      '<div class="download-modal__actions">' +
        '<button type="button" class="btn btn--ghost" data-cancel></button>' +
        '<button type="button" class="btn" data-confirm></button>' +
      '</div>' +
    '</div>';
  document.body.appendChild(modal);

  var eyebrow = modal.querySelector(".download-modal__eyebrow");
  var title = modal.querySelector("h2");
  var body = modal.querySelector(".download-modal__body");
  var fileLine = modal.querySelector(".download-modal__file");
  var policy = modal.querySelector(".download-modal__policy");
  var cancel = modal.querySelector("[data-cancel]");
  var confirm = modal.querySelector("[data-confirm]");

  eyebrow.textContent = copy.eyebrow;
  title.textContent = copy.title;
  body.textContent = copy.body;
  cancel.textContent = copy.cancel;
  confirm.textContent = copy.confirm;
  policy.textContent = copy.policy;
  policy.href = new URL("privacy.html", window.location.href).href;

  var pendingUrl = "";
  var lastFocus = null;

  function close() {
    modal.hidden = true;
    pendingUrl = "";
    if (lastFocus && typeof lastFocus.focus === "function") lastFocus.focus();
  }

  function open(url, fileName, trigger) {
    pendingUrl = url;
    lastFocus = trigger;
    fileLine.textContent = copy.file + fileName;
    modal.hidden = false;
    window.setTimeout(function () { confirm.focus(); }, 0);
  }

  links.forEach(function (link) {
    link.addEventListener("click", function (event) {
      event.preventDefault();
      var url = link.getAttribute("data-download");
      if (!url) return;
      var fileName = url.split("/").pop() || url;
      open(url, fileName, link);
    });
  });

  cancel.addEventListener("click", close);
  modal.addEventListener("click", function (event) {
    if (event.target === modal) close();
  });

  document.addEventListener("keydown", function (event) {
    if (event.key === "Escape" && !modal.hidden) close();
  });

  confirm.addEventListener("click", function () {
    if (!pendingUrl) return;
    var url = pendingUrl;
    close();
    var download = document.createElement("a");
    download.href = url;
    download.download = "";
    document.body.appendChild(download);
    download.click();
    download.remove();
  });
  }

  window.initChaimieDownloads = initDownloads;
  if (document.readyState === "loading") {
    document.addEventListener("DOMContentLoaded", initDownloads);
  } else {
    initDownloads();
  }
})();
