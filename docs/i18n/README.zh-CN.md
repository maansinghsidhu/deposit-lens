# DepositLens — 入住与退房验房及押金台账

**DepositLens** (`com.northfield.depositlens`) 是一款离线优先的 Android 房产验房与押金记账应用，采用 Kotlin、Jetpack Compose、Material 3、Room、DataStore 和 Jetpack Glance 构建。

## 核心功能
- **左右对比差异时间线与房间检查器**：按单元组织房间，对比入住基准与退房审核状态（`无变化`、`正常磨损`、`租客损坏`、`遗失`）。
- **交互式分屏滑块与幽灵叠加画布**：水平拖动配对的房间照片，并调整幽灵叠加层不透明度，以便精确对齐墙壁和家电。
- **正常磨损折旧引擎**：自动按比例分摊内墙漆（3年）、地毯及衬垫（5年）、灯具五金（7年）、家电（10年）及不可折旧的清洁/钥匙费用的耐用年限。
- **不可篡改证据图章**：计算 SHA-256 照片摘要，并在导入或拍摄的照片上嵌入 EXIF/可见日期时间水印。
- **双人房东与租客签字板 + 导出**：免费离线 CSV（防止公式注入）和纯文本摘要导出，以及 Pro 法院适用 PDF 报告、Firebase AI Logic（`gemini-2.5-flash`）中立差异草稿和可选的多设备租客范围 Firestore 同步。
- **原生 Android 集成**：Android 分享面板 / 打开方式图片接收器、活动交接单元的动态应用快捷方式及 Jetpack Glance 主屏幕小部件。

## 开发与支持
- **公司**：Northfield Software LTD (89 Queens Head Road, Birmingham, UK)
- **支持**：`maanindersinghsidhu@gmail.com`
- **隐私政策**：[PRIVACY_POLICY.zh-CN.md](PRIVACY_POLICY.zh-CN.md)
