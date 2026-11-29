# 柴米 Chaimie · 遊戲部落格

[简体中文](README.md) | 繁體中文 | [English](README.en.md)

一個**純靜態**的遊戲主題部落格：只有 HTML、CSS、JavaScript，不需要安裝任何軟體，也不需要「建置」。
把整個資料夾傳到 GitHub 上，就能得到一個可以公開存取的網址。

- GitHub：<https://github.com/Chaimie2026>
- Discord 社群：<https://discord.gg/gscmWhFmUf>
- Steam 群組：<https://steamcommunity.com/groups/Chaimie2026>
- 預計網址：<https://chaimie2026.github.io/my-blog/>
- 語言：繁體中文（預設）、簡體中文、English —— 右上角切換

---

## 一、在電腦上先看效果

直接雙擊 `index.html`，會用瀏覽器打開首頁。這就是你最終的網站樣子。

---

## 二、發佈到 GitHub Pages（不用裝任何軟體）

全程在瀏覽器裡點滑鼠，大約 5 分鐘。

### 第 1 步：登入 GitHub

打開 <https://github.com>，用帳號 `Chaimie2026` 登入。

### 第 2 步：建立倉庫

1. 點右上角 **「+」** → **New repository**。
2. **Repository name** 填 `my-blog`。
3. 可見性選 **Public**（公開）。免費帳號的私有倉庫不能開網頁託管。
4. 按 **Create repository**。

### 第 3 步：上傳檔案

1. 在倉庫頁點 **uploading an existing file**（或 **Add file → Upload files**）。
2. 打開本專案資料夾，**全選所有檔案與資料夾**（Ctrl+A），拖進虛線框。
3. 等檔名全部出現，按 **Commit changes**。

> 一定要把 `index.html`、`assets`、`posts` 都傳上去，並保持資料夾結構。
> 直接把整個資料夾拖進去最省事。

### 第 4 步：開啟網頁託管

1. 倉庫頂部點 **Settings**。
2. 左側選 **Pages**。
3. **Source** 改成 **Deploy from a branch**。
4. **Branch** 選 **main**，目錄保持 **/ (root)**。
5. 按 **Save**。

等 1～2 分鐘重新整理，頂部會出現：
```
Your site is live at https://chaimie2026.github.io/my-blog/
```

---

## 三、目錄結構

```
my-blog/
├── index.html              首頁（社群入口 + 筆記列表）
├── about.html              關於頁（個人資料 + 聯絡方式）
├── legal.html              法律資訊與免責聲明
├── privacy.html            隱私政策（不採集、不追蹤、不使用 Cookie）
├── 404.html                找不到頁面時的提示頁
├── .nojekyll               讓 GitHub Pages 跳過 Jekyll 處理（別刪）
├── README.md               簡體中文說明（預設）
├── README.zh-TW.md         繁體中文說明
├── README.en.md            英文說明
├── assets/
│   ├── css/style.css       全站樣式（預設深色主題）
│   ├── js/main.js          主題、搜尋、篩選、複製等互動
│   ├── js/i18n.js          簡體／英文介面文案（頁面文字已靜態輸出）
│   ├── img/                標誌、文章封面與圖示
│   │   ├── logo.png        圓形標誌（頁首）
│   │   ├── logo-180.png    大圖（手機主畫面圖示）
│   │   └── favicon-64.png  瀏覽器分頁圖示
│   └── files/              PDF 附件
└── posts/
    ├── content-cleanup.html        內容清理完成：首頁只留一篇公告（公告）
    └── code-review.html            代碼審查：把 12 條問題逐條修掉（公告）
```

---

## 四、三種語言怎麼改

- **繁體中文**：直接寫在每個 `.html` 裡，改 HTML 就能改預設語言。
- **簡體中文 / English**：寫在 `assets/js/i18n.js` 裡，找到對應的 `"zh-Hans"` 或 `"en"` 區塊修改。
- 如果某句話沒有翻譯，切換語言時會自動顯示繁體原文，不會變成空白。

頁面上每個可翻譯的元素都有一個 `data-i18n="xxx"` 標記，`i18n.js` 裡用同樣的 `"xxx"` 對應。
改文字時只要保持左右兩邊的 key 一致即可。

---

## 五、怎麼加一篇新筆記

1. 複製 `posts` 裡任一個 `.html`（例如 `code-review.html`），改成新檔名，例如 `my-note.html`。
2. 用記事本打開，改 `<h1>`、日期、閱讀時長、標籤與 `<div class="prose">` 裡的正文。
3. 打開 `index.html`，複製一整塊 `<article class="post-card"> … </article>`，
   改標題、摘要、日期、標籤，以及兩處 `href="posts/新檔名.html"`。
4. 新文章若也要有簡體／英文版，在 `i18n.js` 補上對應的 key。

---

## 六、常見問題

**Q：打開網址顯示 404？**
確認 `index.html` 在倉庫最外層，不是被套在子資料夾裡。再檢查 Settings → Pages 是否已 Save。

**Q：頁面沒有樣式，只有一堆文字？**
`assets` 資料夾沒上傳。回倉庫確認能看到 `assets/css/style.css`。

**Q：想換標誌？**
換掉 `assets/img/` 裡的 `logo.png`、`logo-180.png`、`favicon-64.png` 三個檔案即可（建議正方形圖片）。

**Q：想換顏色？**
打開 `assets/css/style.css`，最上面的 `--accent` 是主色，改成想要的顏色代碼即可。

**Q：Discord 邀請連結失效？**
重新生成永久邀請連結，替換所有 `.html` 裡出現舊連結的地方。
