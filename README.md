# 章鱼记账

支持语音记账的 Android 记账应用，基于 Kotlin + Jetpack Compose + sherpa-onnx 离线语音识别。

## 功能

- 手动记账：支出/收入分类记录
- 语音记账：底部面板一键录音，自动识别金额、分类、类型，支持自动记入
- 账单明细：按日期展示、分类统计、预算环
- 离线语音：基于 sherpa-onnx SenseVoice，无需联网

## 技术栈

- Kotlin + Jetpack Compose
- Hilt 依赖注入
- Room 数据库
- sherpa-onnx 离线语音识别
- Material 3

## 环境要求

- Android Studio Hedgehog (2024.1+) 或更高
- Android SDK 35
- JDK 17
- Gradle 9.3.1

## 搭建步骤

### 1. 克隆项目

```bash
git clone https://github.com/wxy123-oss/ledger-app.git
cd ledger-app
```

### 2. 下载语音模型

项目依赖 sherpa-onnx 的 SenseVoice 中文语音模型，因文件超过 100MB 无法直接放在仓库中。

**Windows：**
```bash
setup-model.bat
```

**Mac/Linux：**
```bash
chmod +x setup-model.sh
./setup-model.sh
```

脚本会自动从 GitHub Releases 下载模型文件（约 159MB）并放到正确位置。

> 模型来源：[sherpa-onnx releases](https://github.com/k2-fsa/sherpa-onnx/releases)

### 3. 构建安装

用 Android Studio 打开项目，点击 ▶ Run，或使用命令行：

```bash
./gradlew assembleDebug
# APK 位于 app/build/outputs/apk/debug/app-debug.apk
```

## 许可证

MIT
