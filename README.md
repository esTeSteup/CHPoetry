# 诗词

一个以中国古典诗词为核心的原生 Android 应用：浏览、检索、收藏、朗读、背诵与创作，同时收录节气、传统颜色、传统节日等传统文化内容。

`com.xiaoyaozhu.chpoetry` · 版本 `0.98.26` · Android 10+（minSdk 29）

## 界面预览

以下截图来自 `main` 分支的稳定版本。

| 首页 | 诗词库 | 诗家库 |
|:---:|:---:|:---:|
| <img src="docs/screenshots/home.webp" width="240" alt="首页"> | <img src="docs/screenshots/library.webp" width="240" alt="诗词库"> | <img src="docs/screenshots/poets.webp" width="240" alt="诗家库"> |

| 诗人详情 | 我的收藏 | 标签管理 |
|:---:|:---:|:---:|
| <img src="docs/screenshots/poet-detail.webp" width="240" alt="诗人详情"> | <img src="docs/screenshots/favorites.webp" width="240" alt="我的收藏"> | <img src="docs/screenshots/categories.webp" width="240" alt="标签管理"> |

| 竹简 | 诗词猜谜 | 写诗 |
|:---:|:---:|:---:|
| <img src="docs/screenshots/traditional.webp" width="240" alt="竹简"> | <img src="docs/screenshots/quiz.webp" width="240" alt="诗词猜谜"> | <img src="docs/screenshots/poem-add.webp" width="240" alt="写诗"> |

| 青竹小轩 | 诗词详情 | 界面设置 |
|:---:|:---:|:---:|
| <img src="docs/screenshots/creative-text.webp" width="240" alt="青竹小轩"> | <img src="docs/screenshots/poem-detail.webp" width="240" alt="诗词详情"> | <img src="docs/screenshots/ui-settings.webp" width="240" alt="界面设置"> |

## 功能特性

### 诗词浏览与检索

- **首页**：今日日期、节气、农历与今日诗句
- **诗词库**：按标题、作者、朝代、内容组合搜索
- **诗家库**：按姓名、朝代、描述组合搜索，查看诗人生平与作品列表
- **标签管理**：多级标签树，支持为诗词关联多个标签

### 阅读与创作

- **诗词详情**：原文、注释、翻译、赏析；TTS 朗读；多级遮挡的背诵模式；收藏、分享卡片、编辑
- **写诗 / 编辑**：在本地新增或修改诗词，与内置诗词共用数据库
- **收藏**：保存喜欢的诗词，记录收藏时间
- **分享**：将首页诗词生成图片卡片保存或分享

### 传统文化

- **竹简**：二十四节气、中国传统颜色、传统节日
- **青竹小轩**：创意文本海报，支持字体、背景、模板，导出图片或文本，保存历史作品

### 互动与个性化

- **诗词猜谜**：答题闯关与本地排行榜
- **朗读**：系统 TTS，可调节语速、音调、音色
- **界面**：支持自定义头像、页面背景、首页文字颜色与悬浮按钮
- **动画**：落叶、花瓣飘落效果，支持绘制并使用自定义花瓣

## 技术栈

| 类别 | 选型 |
| --- | --- |
| 语言 | Java 8 |
| 构建 | Gradle 8.5 + Android Gradle Plugin 8.1.1 |
| SDK | compileSdk 33 / targetSdk 33 / minSdk 29 |
| UI | Material Components 1.8、ViewBinding、Navigation Component、DrawerLayout |
| 架构 | 单 Activity + Navigation + Fragment + ViewModel/LiveData |
| 数据 | SQLite（SQLiteOpenHelper）、assets JSON 流式解析（JsonReader） |
| 图片与动画 | Glide、uCrop、Lottie、RealtimeBlurView |

## 项目结构

```text
app/src/main/
├── java/com/xiaoyaozhu/chpoetry/
│   ├── MainActivity.java          # 单 Activity：侧边栏、导航宿主、数据导入
│   ├── bean/                      # 数据模型（Poem、Poet、Category 等）
│   ├── database/                  # SQLiteOpenHelper、猜谜记录、文本存储
│   ├── adapter/                   # 列表适配器
│   ├── model/                     # 其他数据模型
│   ├── ui/
│   │   ├── home/                  # 首页信息流
│   │   ├── library/               # 诗词库
│   │   ├── poet/                  # 诗家库与诗人详情
│   │   ├── favorite/              # 我的收藏
│   │   ├── categories/            # 标签管理与标签详情
│   │   ├── poemdetail/            # 诗词详情（朗读/背诵/分享）
│   │   ├── poemadd/ poemedit/     # 写诗与编辑
│   │   ├── poemquiz/              # 诗词猜谜与排行榜
│   │   ├── traditional/           # 竹简（节气/传统色/节日）
│   │   ├── creativetext/ storage/ # 青竹小轩与我的文本
│   │   ├── options/               # 设置
│   │   └── custom/                # 自定义花瓣绘制
│   └── utils/                     # TTS、农历、动画、背景、设置等工具
├── assets/
│   ├── authors.json               # 诗家数据
│   └── works.json                 # 诗词数据（约 478 MB，未纳入 Git）
└── res/                           # 布局、主题、导航图、动画等资源
```

## 构建与运行

### 环境要求

- Android Studio（支持 AGP 8.1.1）
- JDK 17
- Android SDK Platform 33
- Gradle 8.5（已由 wrapper 提供）

### 编译 Debug 包

```bash
# Windows
gradlew.bat assembleDebug

# macOS / Linux
./gradlew assembleDebug
```

APK 输出：`app/build/outputs/apk/debug/app-debug.apk`

> 项目已将 Gradle 发行版指向腾讯云镜像，Maven 仓库优先使用阿里云镜像。如网络环境不同，可在 `gradle/wrapper/gradle-wrapper.properties` 和 `settings.gradle` 中调整。

### 发布签名（可选）

`app/build.gradle` 会读取 `.config/keystore.properties`（该文件已在 `.gitignore` 中忽略）：

```properties
store_file=...
store_password=...
key_alias=...
key_password=...
```

文件不存在时，Release 构建将不使用签名配置。

## 数据准备

诗家数据 `assets/authors.json` 已随仓库提供；诗词数据 `works.json` 约 478 MB，超过 GitHub 单文件限制，**未包含在仓库中**，需要在本地放入：

```text
app/src/main/assets/works.json
```

首次运行后，通过右上角菜单导入数据：

1. **导入诗词数据**：解析 `works.json` 并写入 `poems` 表
2. **导入诗家数据**：解析 `authors.json` 并写入 `poets` 表

导入在后台线程执行，通知栏显示进度；重新导入会先清空对应数据表。首次导入数据量较大，请耐心等待。

### JSON 字段

`works.json` 为对象数组，字段如下：

`Id`、`Title`、`Dynasty`、`Author`、`AuthorId`、`Kind`、`Content`、`Translation`、`Comment`、`Intro`、`Annotation`、`PostsCount`

`authors.json` 为对象数组，字段如下：

`Id`、`Name`、`Dynasty`、`Desc`、`BirthYear`、`DeathYear`

## 数据库

数据库文件为 `mydatabase.db`（版本 7），主要表：

| 表 | 用途 |
| --- | --- |
| `poems` | 诗词主数据（导入数据与本地新增诗词） |
| `poets` | 诗家数据 |
| `mypoems` | 收藏的诗词（含收藏时间等字段） |
| `categories` | 标签，支持父子层级 |
| `poem_categories` | 诗词与标签的多对多关联 |
| `category_closure` | 标签树闭包表，用于层级查询 |

## Material 3 改版（进行中）

Material 3 界面改版在本地 `feature/md3-ui` 分支进行，尚未合入 `main`。该分支还包含首页信息流、搜索栏折叠等界面增强，设计阶段与改动记录位于分支的 `docs/design/` 目录。

GitHub 上的快照对应 `main` 分支，因此不包含这些改动与文档。

## 后续计划

- 完成 Material 3 改版并合入 `main`
- 诗词搜索接入 FTS5，提升全文检索性能
- Edge-to-edge 与沉浸式布局适配
- Material You 动态取色

## 仓库说明

GitHub 上的 `main` 是本地 `main` 分支的**代码快照**：每次更新都会用一个不含 `works.json` 的新提交覆盖，因此不包含完整的本地提交历史。完整的 Git 历史、数据文件与 `feature/md3-ui` 开发分支保留在本地。

## 作者

- GitHub：[@esTeSteup](https://github.com/esTeSteup)

## 许可

本仓库暂未声明开源许可证。
