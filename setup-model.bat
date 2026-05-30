@echo off
echo ========================================
echo   记账 App - 模型文件下载
echo ========================================
echo.
echo 正在下载 sherpa-onnx 语音模型 (约159MB)...
echo.

set MODEL_URL=https://github.com/k2-fsa/sherpa-onnx/releases/download/asr-models/sherpa-onnx-sense-voice-zh-en-ja-ko-yue-int8-2025-09-09.tar.bz2
set ASSETS_DIR=app\src\main\assets\sensevoice
set TEMP_DIR=temp_model

if not exist "%ASSETS_DIR%" mkdir "%ASSETS_DIR%"

if exist "%ASSETS_DIR%\model.int8.onnx" (
    echo 模型文件已存在，跳过下载。
    echo 如需重新下载，请先删除 %ASSETS_DIR%\model.int8.onnx
    goto :end
)

echo 下载地址: %MODEL_URL%
echo 保存到: %ASSETS_DIR%
echo.

REM 使用 PowerShell 下载（Windows 自带）
powershell -Command "& { Invoke-WebRequest -Uri '%MODEL_URL%' -OutFile '%TEMP_DIR%.tar.bz2'; tar -xf '%TEMP_DIR%.tar.bz2' -C .; del '%TEMP_DIR%.tar.bz2' }"

if exist "model.int8.onnx" (
    move /Y model.int8.onnx "%ASSETS_DIR%\"
    echo 模型下载完成!
) else (
    echo 下载失败，请检查网络连接后重试。
    echo 也可以手动下载: %MODEL_URL%
    echo 解压后将 model.int8.onnx 放到 %ASSETS_DIR% 目录下
)

:end
echo.
pause
