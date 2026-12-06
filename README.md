# 王者助手（悬浮球版）

Android Studio 项目，面向 Android 15/16（compileSdk/targetSdk 36）。

## 当前版本
- 黑色电竞风迷你悬浮球，可拖动、点击展开/收起
- 悬浮面板：对局计时开始/暂停/重置
- 技能冷却手动记录提示
- 英雄资料、战术笔记入口占位
- 前台服务通知，支持 Android 8+
- 不读取游戏内存、不修改游戏客户端、不提供敌方透视或自动操作

## 构建 APK
1. 安装 Android Studio（建议最新稳定版）及 Android SDK Platform 36。
2. 用 Android Studio 打开本文件夹，等待 Gradle Sync。
3. 如提示安装 Android Gradle Plugin / Kotlin 插件，允许下载。
4. 选择 Build > Build Bundle(s) / APK(s) > Build APK(s)。
5. APK 通常位于 `app/build/outputs/apk/debug/app-debug.apk`。

## 首次使用
1. 安装并打开“王者助手”。
2. 点击“开启悬浮球”，在系统设置中允许“显示在其他应用上层”。
3. 返回应用，再次点击开启。
4. Android 13+ 如提示通知权限，请允许，以便前台服务正常显示运行通知。
5. 进入游戏后可拖动悬浮球，点击展开菜单。

## 说明
Android 15/16 对后台启动和前台服务有系统限制。建议从应用界面手动开启悬浮球。部分手机厂商的省电策略可能需要将应用设为允许后台运行。


## 自动云端编译（无需本地 Android Studio）
1. 在 GitHub 创建一个空仓库。
2. 将本项目 ZIP 解压，把里面所有文件和 `.github` 隐藏文件夹一起上传到仓库根目录。
3. 确认默认分支为 `main`。上传后会自动触发 GitHub Actions 编译。
4. 在仓库页面打开 Actions，进入最新的 `Build Android APK` 工作流。
5. 等待任务显示绿色成功，然后在页面底部 Artifacts 下载 `KingAssistant-debug-apk`。
6. 解压 Artifact，里面的 `app-debug.apk` 就能传到安卓手机安装。

也可以在 Actions 页面手动运行 `Build Android APK`。
注意：GitHub 账号需要能使用 GitHub Actions；首次运行可能需要在仓库 Settings > Actions 中启用 Actions。
