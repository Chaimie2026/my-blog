# Chaimie · Game Blog

[简体中文](README.md) | [繁體中文](README.zh-TW.md) | English

A **pure static** game-themed blog built with only HTML, CSS, and JavaScript. No installation and no build step.
Upload the whole folder to GitHub and you get a public URL.

- GitHub: <https://github.com/Chaimie2026>
- Discord community: <https://discord.gg/gscmWhFmUf>
- Steam group: <https://steamcommunity.com/groups/Chaimie2026>
- Expected URL: <https://chaimie2026.github.io/my-blog/>
- Languages: Traditional Chinese (default), Simplified Chinese, English — switch at the top right

---

## 1. Preview on your computer

Double-click `index.html` to open the homepage in your browser. This is exactly what the final site looks like.

---

## 2. Publish to GitHub Pages (no software required)

Everything happens in the browser, in about 5 minutes.

### Step 1: Sign in to GitHub

Open <https://github.com> and sign in with the account `Chaimie2026`.

### Step 2: Create a repository

1. Click **+** in the top right → **New repository**.
2. Set **Repository name** to `my-blog`.
3. Choose **Public**. Free accounts cannot host Pages from private repositories.
4. Click **Create repository**.

### Step 3: Upload files

1. On the repository page, click **uploading an existing file** (or **Add file → Upload files**).
2. Open this project folder, select all files and folders (Ctrl+A), and drag them into the dashed box.
3. Wait until every file name appears, then click **Commit changes**.

> Make sure `index.html`, `assets`, and `posts` are uploaded and the folder structure is preserved.
> Dragging the whole folder in is the easiest way.

### Step 4: Enable Pages

1. Click **Settings** at the top of the repository.
2. Select **Pages** on the left.
3. Set **Source** to **Deploy from a branch**.
4. Choose **main** as the **Branch** and keep the folder as **/ (root)**.
5. Click **Save**.

Wait 1–2 minutes and refresh. You will see:
```
Your site is live at https://chaimie2026.github.io/my-blog/
```

---

## 3. Directory structure

```
my-blog/
├── index.html              Homepage (community links + post list)
├── about.html              About page (profile + contact)
├── legal.html              Legal information and disclaimer
├── privacy.html            Privacy policy (no collection, no tracking, no cookies)
├── 404.html                Not-found page
├── .nojekyll               Skips Jekyll processing on GitHub Pages (do not delete)
├── README.md               Simplified Chinese guide (default)
├── README.zh-TW.md         Traditional Chinese guide
├── README.en.md            English guide
├── assets/
│   ├── css/style.css       Site styles (dark theme by default)
│   ├── js/main.js          Theme, search, filters, copy, and other interactions
│   ├── js/i18n.js          Simplified Chinese / English UI strings (page text is static)
│   ├── img/                Logo, post covers, and icons
│   │   ├── logo.png        Round logo (header)
│   │   ├── logo-180.png    Large icon (mobile home screen)
│   │   └── favicon-64.png  Browser tab icon
│   └── files/              PDF attachments
└── posts/
    ├── content-cleanup.html        Content cleanup: one notice on the homepage (Notice)
    └── code-review.html            Code review: fixing 12 issues one by one (Notice)
```

---

## 4. Editing the three languages

- **Traditional Chinese**: written directly in each `.html` file. Edit the HTML to change the default language.
- **Simplified Chinese / English**: stored in `assets/js/i18n.js`. Find the `"zh-Hans"` or `"en"` block and edit it.
- If a string has no translation, switching languages falls back to the Traditional Chinese text instead of showing a blank.

Every translatable element has a `data-i18n="xxx"` attribute, and `i18n.js` uses the same `"xxx"` key.
Just keep the keys on both sides identical when you change text.

---

## 5. Adding a new post

1. Copy any `.html` file in `posts` (for example `code-review.html`) and rename it, for example `my-note.html`.
2. Open it in a text editor and change the `<h1>`, date, reading time, tags, and the body inside `<div class="prose">`.
3. Open `index.html`, copy a whole `<article class="post-card"> … </article>` block, and change the title, excerpt, date, tags, and both `href="posts/new-file.html"` links.
4. If the new post also needs Simplified Chinese / English versions, add the corresponding keys in `i18n.js`.

---

## 6. FAQ

**Q: The URL shows 404?**
Make sure `index.html` is at the root of the repository, not inside a subfolder. Then check that Settings → Pages has been saved.

**Q: The page has no styles, just plain text?**
The `assets` folder was not uploaded. Check that `assets/css/style.css` exists in the repository.

**Q: How do I change the logo?**
Replace `logo.png`, `logo-180.png`, and `favicon-64.png` in `assets/img/` (square images recommended).

**Q: How do I change the colors?**
Open `assets/css/style.css`. The `--accent` variable at the top is the main color; change it to your preferred color code.

**Q: The Discord invite link expired?**
Generate a new permanent invite and replace the old link everywhere it appears in the `.html` files.
