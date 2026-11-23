# NotePad 记事本

期中考核 — NotePad 记事本应用扩展

## 项目概述

基于 Android 官方 NotePad 示例源码实现的功能扩展。采用 Kotlin + SQLite + RecyclerView + CardView 构建，支持笔记的增删改查、搜索、排序、主题切换、笔记颜色、分享与导出等功能。

## 基本功能

### 1. 笔记列表显示时间戳

笔记列表使用 RecyclerView + CardView 实现卡片式布局，每条卡片包含：

- **标题** — 粗体，超长截断显示
- **内容预览** — 最多两行，换行符转为空格
- **修改时间** — `yyyy-MM-dd HH:mm` 格式

时间戳来源于数据库 `updated` 字段，每次保存（新建或编辑）时自动更新。

### 2. 笔记内容搜索

列表页顶部提供搜索框，输入时实时过滤：

- 同时匹配 **标题** 和 **内容**（SQL `title LIKE ? OR content LIKE ?`）
- 使用 SQL `%keyword%` 模糊匹配，不区分大小写
- 搜索无结果时显示空态提示

## 扩展功能（共 4 项）

### 功能一：笔记排序

菜单中提供三种排序方式：

| 排序方式 | SQL 排序 |
| --- | --- |
| 按修改时间（新→旧） | `updated DESC, _id DESC` |
| 按修改时间（旧→新） | `updated ASC, _id ASC` |
| 按标题（A→Z） | `title COLLATE NOCASE ASC, updated DESC` |

排序偏好通过 SharedPreferences 持久化，重启后保留。

### 功能二：深色/浅色主题切换

菜单一键切换深色或浅色主题：

- 使用 `AppCompatDelegate.setDefaultNightMode()` 切换
- 在 `values-night/colors.xml` 中定义深色配色
- 主题偏好通过 SharedPreferences 持久化，App 重启时自动应用
- 笔记卡片、编辑页背景等颜色属性均使用 `?android:attr/` 主题引用，跟随系统切换

### 功能三：笔记颜色

编辑页菜单可选择笔记背景颜色，共 7 种：默认、黄、绿、蓝、粉、紫、橙。

- 颜色值（ARGB）存入数据库 `color` 字段（`INTEGER`）
- 列表卡片背景色与编辑页背景色同步生效
- 卡片带自定义颜色时，文字颜色调整为深色调以保证可读性

### 功能四：分享与导出

- **单条分享** — 编辑页菜单，使用 `Intent.ACTION_SEND` + `createChooser` 调用系统分享面板
- **全部导出** — 列表页菜单，将所有笔记拼接为纯文本（含标题、时间、分隔线），同样通过分享面板输出

## 技术实现

### 架构

```
NoteListActivity   ←→   NoteEditorActivity
      │                        │
      └─────── NoteDbHelper ───┘
                    │
                 SQLite (notepad.db)
```

### 关键类

| 类名 | 职责 |
| --- | --- |
| `NoteListActivity` | 列表页，搜索、排序、主题切换、导出全部 |
| `NoteEditorActivity` | 编辑页，保存、分享、选色、删除 |
| `NoteAdapter` | RecyclerView 适配器，卡片式渲染 |
| `NoteDbHelper` | SQLiteOpenHelper，CRUD + 搜索 + 排序 |
| `Note` | 数据类（id, title, content, created, updated, color） |
| `NoteSort` | 枚举：UPDATED_DESC / UPDATED_ASC / TITLE_ASC |
| `Prefs` | SharedPreferences 封装（sort、darkTheme） |
| `TimeUtils` | 时间戳格式化 |
| `ThemeUtils` | 解析主题属性颜色 |

### 数据库

表名：`notes`，版本 1：

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `_id` | INTEGER PK | 自增主键 |
| `title` | TEXT | 笔记标题 |
| `content` | TEXT | 笔记内容 |
| `created` | INTEGER | 创建时间戳 |
| `updated` | INTEGER | 修改时间戳 |
| `color` | INTEGER | 背景色 ARGB，0 表示默认 |

### 持久化

| 数据 | 存储方式 |
| --- | --- |
| 笔记内容 | SQLite |
| 排序偏好 | SharedPreferences `notepad_prefs` / `sort` |
| 主题偏好 | SharedPreferences `notepad_prefs` / `dark_theme` |

### 主要依赖

- `androidx.appcompat:appcompat` — 主题、AppCompatDelegate
- `androidx.recyclerview:recyclerview` — 列表
- `androidx.cardview:cardview` — 卡片样式
- `androidx.core:core` — ContextCompat

## 目录结构

```
NotePad/
├── app/
│   ├── build.gradle.kts
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/example/notepad/
│       │   ├── NoteListActivity.kt
│       │   ├── NoteEditorActivity.kt
│       │   ├── NoteAdapter.kt
│       │   ├── NoteDbHelper.kt
│       │   ├── Note.kt
│       │   ├── Prefs.kt
│       │   ├── TimeUtils.kt
│       │   └── NoteApp.kt
│       └── res/
│           ├── layout/
│           ├── menu/
│           ├── drawable/
│           ├── values/
│           └── values-night/
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
└── gradle/wrapper/
```

## 运行

使用 Android Studio 打开 `NotePad` 目录，或命令行：

```bash
cd NotePad
./gradlew assembleDebug       # Windows: gradlew.bat assembleDebug
```

生成 APK 位于 `app/build/outputs/apk/debug/app-debug.apk`。

## 评分对照

| 评分项 | 满分 | 实现情况 |
| --- | --- | --- |
| 笔记列表时间戳 | 5 | ✅ 已实现，卡片底部显示修改时间 |
| 笔记内容搜索 | 5 | ✅ 已实现，标题+内容模糊搜索 |
| 扩展功能（≥2 项） | 8 | ✅ 已实现 4 项：排序、主题、颜色、分享导出 |
| README 文档 | 2 | ✅ 本文档 |
| **合计** | **20** | |
