# 实验1：Android 开发基础

## 一、实验内容

按照实验指导书完成 Android 开发环境的搭建与第一个工程的创建：

1. 安装 Android Studio 与 Git
2. 创建第一个 Android 工程
3. 配置 `.gitignore`，忽略构建产物与本地配置
4. 将工程同步到 GitHub

本仓库中的 `实验1-AndroidBasics` 即为第一个工程，除了默认的 Hello World，还额外加入了按钮点击计数和 Activity 生命周期日志，用于验证工程可以正常编译、运行与调试。

## 二、环境

| 项目 | 版本 |
| --- | --- |
| Android Studio | 2026.1.4（Quail 4） |
| Gradle | 8.13 |
| Android Gradle Plugin | 8.12.0 |
| Kotlin | 2.0.21 |
| compileSdk | 37 |
| minSdk | 24 |
| targetSdk | 34 |
| JDK | 17+ |

## 三、创建工程的步骤

1. 打开 Android Studio → `New Project` → `Empty Views Activity`
2. 填写工程名 `AndroidBasics`、包名 `com.example.androidbasics`、语言 `Kotlin`
3. 等待 Gradle 首次同步（会下载依赖，耗时较长）
4. 点击 Run，选择模拟器或真机，确认应用能启动

## 四、忽略文件配置

Android 工程会产生大量不应提交的文件，`.gitignore` 至少应包含：

```gitignore
*.iml
.gradle/
local.properties
.idea/
.DS_Store
build/
captures/
.externalNativeBuild/
.cxx/
```

其中 `local.properties` 记录的是本机 SDK 路径（`sdk.dir=E:\Dev\Android\Sdk`），不同电脑路径不同，必须忽略；`build/` 是编译产物，同样不入库。

## 五、同步到 GitHub

```bash
git init
git add .
git commit -m "实验1：创建第一个 Android 工程"
git remote add origin https://github.com/<用户名>/<仓库名>.git
git push -u origin master
```

如果仓库已存在（本仓库就是），只需把工程目录加入已有的仓库并推送：

```bash
git add 安卓实验/实验1-AndroidBasics
git commit -m "实验1：Android 开发基础工程"
git push
```

## 六、运行

用 Android Studio 打开 `实验1-AndroidBasics` 目录，等待同步完成后点击 Run。

命令行构建（Windows）：

```bash
cd 实验1-AndroidBasics
gradlew.bat assembleDebug
```

APK 输出路径：

```
app/build/outputs/apk/debug/app-debug.apk
```

## 七、工程结构

```
实验1-AndroidBasics/
├── app/
│   ├── build.gradle.kts
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/example/androidbasics/
│       │   └── MainActivity.kt
│       └── res/
│           ├── layout/activity_main.xml
│           ├── drawable/ic_launcher.xml
│           └── values/strings.xml、colors.xml、themes.xml
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
└── gradle/wrapper/
```

## 八、界面与功能

主界面包含四部分：

- **Hello Android** 标题
- 姓名与学号
- 点击计数文本（初始「已点击 0 次」）
- 「点我一下」按钮

点击按钮后：

1. 计数加一，文本实时更新
2. 弹出 Toast 提示「第 N 次点击」

同时 `MainActivity` 重写了全部生命周期回调，并输出 `Log.d` 日志。打开 Logcat 过滤 `MainActivity`，可以按顺序看到：

```
onCreate → onStart → onResume
（按 Home 键）onPause → onStop
（重新进入）onRestart → onStart → onResume
（返回键退出）onPause → onStop → onDestroy
```

这是理解 Android 页面生命周期最直观的方式。

## 九、实现说明

主界面用纵向 `LinearLayout` 居中排布，所有文案放在 `strings.xml` 中，颜色统一在 `colors.xml` 定义、主题在 `themes.xml` 中引用，不把硬编码写进布局。

`MainActivity` 继承自 `android.app.Activity`，没有引入任何第三方依赖，编译最快，适合作为第一个工程。

核心代码：

```kotlin
override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    setContentView(R.layout.activity_main)
    Log.d(TAG, "onCreate：界面创建完成")

    countView = findViewById(R.id.tv_count)
    findViewById<Button>(R.id.btn_click).setOnClickListener {
        clickCount++
        countView.text = getString(R.string.click_count, clickCount)
        Toast.makeText(this, getString(R.string.toast_clicked, clickCount), Toast.LENGTH_SHORT).show()
    }
}
```

## 十、常见问题

| 现象 | 原因 | 解决 |
| --- | --- | --- |
| 同步失败 `Could not resolve` | 网络无法访问 Google 仓库 | 使用阿里云镜像或在 `settings.gradle.kts` 配置代理 |
| 报错 `SDK location not found` | 缺少 `local.properties` | 在工程根目录新建并写入 `sdk.dir=本机SDK路径` |
| 运行按钮灰色 | 未配置运行设备 | 创建模拟器（Device Manager）或连接真机开启 USB 调试 |
| 图标不显示 | 使用矢量图标但 minSdk 过低 | 本工程 minSdk 为 24，支持矢量图 |
