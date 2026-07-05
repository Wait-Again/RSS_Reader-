# 📰 RSS Reader

<p align="center">
  <img src="https://img.shields.io/badge/Java-17-orange?logo=openjdk&logoColor=white" alt="Java 17">
  <img src="https://img.shields.io/badge/JavaFX-17.0.2-blueviolet?logo=javafx&logoColor=white" alt="JavaFX 17">
  <img src="https://img.shields.io/badge/Maven-Build-red?logo=apachemaven&logoColor=white" alt="Maven">
  <img src="https://img.shields.io/badge/Rome-2.1.0-green?logo=rss&logoColor=white" alt="Rome RSS">
  <img src="https://img.shields.io/badge/Apache%20HttpClient-5.3.1-blue?logo=apache&logoColor=white" alt="HttpClient">
  <img src="https://img.shields.io/badge/License-MIT-success" alt="License">
</p>

<p align="center">
  <strong>一个基于 JavaFX 构建的轻量级、跨平台桌面 RSS 阅读器</strong>
</p>

<p align="center">
  <a href="#-功能特性">功能特性</a> •
  <a href="#-项目结构">项目结构</a> •
  <a href="#-快速开始">快速开始</a> •
  <a href="#-技术栈">技术栈</a> •
  <a href="#-架构设计">架构设计</a> •
  <a href="#-截图预览">截图预览</a> •
  <a href="#-许可证">许可证</a>
</p>

---

## ✨ 功能特性

| 功能 | 描述 |
|------|------|
| 🔗 **订阅管理** | 添加、删除 RSS/Atom 订阅源，支持自动补全协议 |
| 🔄 **一键刷新** | 多线程并发拉取所有订阅源的最新文章 |
| 📋 **三栏布局** | 订阅列表 / 文章列表 / 内容预览，经典高效 |
| 🌐 **内置浏览器** | WebView 渲染文章 HTML 内容，支持图片与富文本 |
| 🔗 **原文跳转** | 一键在系统浏览器中打开文章原文链接 |
| 💾 **本地持久化** | 订阅信息自动保存为 `feeds.json`，重启不丢失 |
| ⚡ **异步加载** | 后台线程池并发请求，UI 流畅不卡顿 |
| 📡 **多格式支持** | 兼容 RSS 2.0 / Atom 1.0 / RDF 等主流订阅格式 |

---

## 📁 项目结构

```
rss-reader/
├── pom.xml                          # Maven 构建配置
└── src/
    ├── main/
    │   └── java/
    │       └── net/wait_again/rssreader/
    │           ├── Main.java              # 🚀 程序入口 (JavaFX Application)
    │           ├── model/
    │           │   ├── Feed.java          # 📦 订阅源数据模型
    │           │   └── FeedItem.java      # 📦 文章条目数据模型
    │           ├── service/
    │           │   ├── RssFetcher.java    # 🌐 HTTP 抓取服务
    │           │   └── RssParser.java     # 📡 RSS/Atom 解析服务
    │           ├── ui/
    │           │   └── MainView.java      # 🖥️ 主界面 (JavaFX UI)
    │           └── util/
    │               └── FileUtil.java      # 💾 文件持久化工具
    └── test/
        └── java/
            └── net/Wait_Again/            # 🧪 单元测试
```

---

## 🚀 快速开始

### 环境要求

- ☕ **JDK 17+**
- 📦 **Maven 3.6+**

### 构建与运行

```bash
# 克隆仓库
git clone https://github.com/Wait-Again/RSS_Reader.git
cd RSS_Reader

# 编译构建
mvn clean compile

# 运行应用
mvn javafx:run
```

### 使用说明

1. **添加订阅** — 在顶部输入框中粘贴 RSS/Atom 地址，点击「添加订阅」
2. **浏览文章** — 点击左侧订阅列表中的源，中间区域展示文章列表
3. **阅读内容** — 点击文章标题，右侧 WebView 展示完整内容
4. **打开原文** — 点击「打开原文」按钮，在系统浏览器中查看原始页面
5. **刷新订阅** — 点击「刷新订阅」按钮，并发拉取所有订阅源的最新文章
6. **删除订阅** — 选中订阅源后点击「删除订阅」

---

## 🛠️ 技术栈

| 技术 | 版本 | 用途 |
|------|------|------|
| **Java** | 17 | 编程语言 |
| **JavaFX** | 17.0.2 | GUI 框架（控件 + WebView） |
| **Rome** | 2.1.0 | RSS/Atom Feed 解析 |
| **Apache HttpClient 5** | 5.3.1 | HTTP 请求 |
| **Gson** | 2.10.1 | JSON 序列化/反序列化 |
| **JUnit 5** | 5.11.0 | 单元测试 |
| **Maven** | — | 构建工具 |

---

## 🏗️ 架构设计

```
┌──────────────────────────────────────────────────────────┐
│                    JavaFX Application                     │
│                                                           │
│  ┌─────────────┐  ┌──────────────┐  ┌─────────────────┐ │
│  │  订阅列表    │  │   文章列表    │  │   WebView 内容   │ │
│  │ (ListView)  │  │  (ListView)  │  │   (WebView)     │ │
│  └──────┬──────┘  └──────┬───────┘  └────────┬────────┘ │
│         │                │                    │          │
│  ───────┴────────────────┴────────────────────┴────────  │
│                       MainView (UI 控制层)                 │
│  ───────┬────────────────┬────────────────────┬────────  │
│         │                │                    │          │
│  ┌──────┴──────┐  ┌──────┴───────┐  ┌────────┴────────┐ │
│  │ RssFetcher  │  │  RssParser   │  │    FileUtil     │ │
│  │ (HTTP 抓取)  │  │ (Feed 解析)  │  │  (JSON 持久化)  │ │
│  └──────┬──────┘  └──────┬───────┘  └────────┬────────┘ │
│         │                │                    │          │
│         │           ┌────┴────┐          ┌────┴────┐     │
│         └──────────▶│  Feed   │◀─────────│ feeds.json│    │
│                     │ FeedItem│          └─────────┘     │
│                     └─────────┘                          │
└──────────────────────────────────────────────────────────┘
```

### 核心设计

- **MVC 分层** — Model（Feed/FeedItem）、View（MainView）、Service（Fetcher/Parser）职责清晰
- **线程池并发** — `ExecutorService` 4 线程并发抓取，`Platform.runLater()` 回到 UI 线程更新
- **进度反馈** — 刷新时显示 `ProgressIndicator`，完成后自动隐藏
- **持久化策略** — 仅保存订阅元数据（title/url/description/link），文章内容每次刷新实时拉取

---

## 📸 截图预览

> 应用启动后呈现经典三栏布局：
>
> - **左栏** — 订阅源列表 + 删除按钮
> - **中栏** — 当前订阅的文章标题列表
> - **右栏** — WebView 渲染的文章全文内容 + 打开原文按钮
> - **顶栏** — RSS 地址输入 + 添加/刷新按钮 + 进度指示器

---

## 📄 许可证

本项目基于 [MIT License](LICENSE) 开源，欢迎自由使用和修改。

---

<p align="center">
  Made with ☕ by <a href="https://github.com/Wait-Again">Wait-Again</a>
</p>
