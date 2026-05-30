#!/bin/bash
echo "========================================"
echo "  记账 App - 模型文件下载"
echo "========================================"
echo ""
echo "正在下载 sherpa-onnx 语音模型..."

MODEL_URL="https://github.com/k2-fsa/sherpa-onnx/releases/download/asr-models/sherpa-onnx-sense-voice-zh-en-ja-ko-yue-int8-2025-09-09.tar.bz2"
ASSETS_DIR="app/src/main/assets/sensevoice"

mkdir -p "$ASSETS_DIR"

if [ -f "$ASSETS_DIR/model.int8.onnx" ]; then
    echo "模型文件已存在，跳过下载。"
    echo "如需重新下载，请先删除 $ASSETS_DIR/model.int8.onnx"
    exit 0
fi

echo "下载地址: $MODEL_URL"
echo "保存到: $ASSETS_DIR"
echo ""

TEMP_FILE="temp_model.tar.bz2"
curl -L -o "$TEMP_FILE" "$MODEL_URL" && \
tar -xf "$TEMP_FILE" && \
mv model.int8.onnx "$ASSETS_DIR/" && \
rm -f "$TEMP_FILE" && \
echo "模型下载完成!" || {
    echo "下载失败，请检查网络连接后重试。"
    echo "也可以手动下载: $MODEL_URL"
    echo "解压后将 model.int8.onnx 放到 $ASSETS_DIR 目录下"
}
