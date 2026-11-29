# 柴米 Chaimie · 游戏博客

简体中文 | [繁體中文](README.zh-TW.md) | [English](README.en.md)

一个**纯静态**的游戏主题博客：只有 HTML、CSS、JavaScript，不需要安装任何软件，也不需要「构建」。
把整个文件夹传到 GitHub 上，就能得到一个可以公开访问的网址。

- GitHub：<https://github.com/Chaimie2026>
- Discord 社群：<https://discord.gg/gscmWhFmUf>
- Steam 群组：<https://steamcommunity.com/groups/Chaimie2026>
- 预计网址：<https://chaimie2026.github.io/my-blog/>
- 语言：繁体中文（默认）、简体中文、English —— 右上角切换

---

## 一、在电脑上先看效果

直接双击 `index.html`，会用浏览器打开首页。这就是你最终的网站样子。

---

## 二、发布到 GitHub Pages（不用装任何软件）

全程在浏览器里点鼠标，大约 5 分钟。

### 第 1 步：登录 GitHub

打开 <https://github.com>，用账号 `Chaimie2026` 登录。

### 第 2 步：创建仓库

1. 点右上角 **「+」** → **New repository**。
2. **Repository name** 填 `my-blog`。
3. 可见性选 **Public**（公开）。免费账号的私有仓库不能开启网页托管。
4. 按 **Create repository**。

### 第 3 步：上传文件

1. 在仓库页点 **uploading an existing file**（或 **Add file → Upload files**）。
2. 打开本项目文件夹，**全选所有文件与文件夹**（Ctrl+A），拖进虚线框。
3. 等文件名全部出现，按 **Commit changes**。

> 一定要把 `index.html`、`assets`、`posts` 都传上去，并保持文件夹结构。
> 直接把整个文件夹拖进去最省事。

### 第 4 步：开启网页托管

1. 仓库顶部点 **Settings**。
2. 左侧选 **Pages**。
3. **Source** 改成 **Deploy from a branch**。
4. **Branch** 选 **main**，目录保持 **/ (root)**。
5. 按 **Save**。

等 1～2 分钟刷新，顶部会出现：
```
Your site is live at https://chaimie2026.github.io/my-blog/
```

---

## 三、目录结构

```
my-blog/
├── index.html              首页（社群入口 + 笔记列表）
├── about.html              关于页（个人资料 + 联系方式）
├── legal.html              法律信息与免责声明
├── privacy.html            隐私政策（不采集、不追踪、不使用 Cookie）
├── 404.html                找不到页面时的提示页
├── .nojekyll               让 GitHub Pages 跳过 Jekyll 处理（别删）
├── README.md               简体中文说明（默认）
├── README.zh-TW.md         繁体中文说明
├── README.en.md            英文说明
├── assets/
│   ├── css/style.css       全站样式（默认深色主题）
│   ├── js/main.js          主题、搜索、筛选、复制等互动
│   ├── js/i18n.js          简体／英文界面文案（页面文字已静态输出）
│   ├── img/                标志、文章封面与图标
│   │   ├── logo.png        圆形标志（页首）
│   │   ├── logo-180.png    大图（手机主屏幕图标）
│   │   └── favicon-64.png  浏览器标签页图标
│   └── files/              PDF 附件
└── posts/
    ├── content-cleanup.html        内容清理完成：首页只留一篇公告（公告）
    └── code-review.html            代码审查：把 12 条问题逐条修掉（公告）
```

---

## 四、三种语言怎么改

- **繁体中文**：直接写在每个 `.html` 里，改 HTML 就能改默认语言。
- **简体中文 / English**：写在 `assets/js/i18n.js` 里，找到对应的 `"zh-Hans"` 或 `"en"` 区块修改。
- 如果某句话没有翻译，切换语言时会自动显示繁体原文，不会变成空白。

页面上每个可翻译的元素都有一个 `data-i18n="xxx"` 标记，`i18n.js` 里用同样的 `"xxx"` 对应。
改文字时只要保持左右两边的 key 一致即可。

---

## 五、怎么加一篇新笔记

1. 复制 `posts` 里任一个 `.html`（例如 `code-review.html`），改成新文件名，例如 `my-note.html`。
2. 用记事本打开，改 `<h1>`、日期、阅读时长、标签与 `<div class="prose">` 里的正文。
3. 打开 `index.html`，复制一整块 `<article class="post-card"> … </article>`，
   改标题、摘要、日期、标签，以及两处 `href="posts/新文件名.html"`。
4. 新文章若也要有简体／英文版，在 `i18n.js` 补上对应的 key。

---

## 六、常见问题

**Q：打开网址显示 404？**
确认 `index.html` 在仓库最外层，不是被套在子文件夹里。再检查 Settings → Pages 是否已 Save。

**Q：页面没有样式，只有一堆文字？**
`assets` 文件夹没上传。回仓库确认能看到 `assets/css/style.css`。

**Q：想换标志？**
换掉 `assets/img/` 里的 `logo.png`、`logo-180.png`、`favicon-64.png` 三个文件即可（建议正方形图片）。

**Q：想换颜色？**
打开 `assets/css/style.css`，最上面的 `--accent` 是主色，改成想要的颜色代码即可。

**Q：Discord 邀请链接失效？**
重新生成永久邀请链接，替换所有 `.html` 里出现旧链接的地方。
