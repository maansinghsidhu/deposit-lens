# 隐私政策 — DepositLens

**生效日期：** 2026年12月27日  
**开发者：** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**地址：** 89 Queens Head Road, Birmingham, UK  
**在线网址：** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#deposit-lens

## 1. 离线优先本地存储
DepositLens 默认 100% 离线运行，无强制账号或注册墙。验房单元、房间检查表、折旧计算、签字笔迹以及加盖时间戳的验房照片均本地存储在设备的私有应用存储空间内（Room 数据库、DataStore 首选项和本地文件）。

## 2. 相机与共享照片访问
DepositLens 仅在您选择在验房期间拍摄房间照片时请求 `android.permission.CAMERA`，并访问您通过 Android 分享面板显式选择或共享的图片，以计算 SHA-256 证据哈希并应用可见的日期/时间水印。

## 3. 可选的 Pro 云同步与 Firebase AI Logic
- **可选的 Google 登录与云端 Firestore 同步**：如果您选择在设置中通过 Google Credential Manager 登录，您的记录将隔离至经身份验证的用户路径下名为 `deposit-lens` 的 Firestore 数据库中。
- **Firebase AI Logic (`gemini-2.5-flash`)**：当您在联网状态下明确点击 Pro 版中的 **草拟中立差异描述 (AI)** 时，所选房间对的元数据和照片将被发送至 Firebase AI Logic，仅用于生成中立的状况摘要。绝不会将任何数据用于第三方广告。

## 4. Google Play 计费
订阅和一次性 Pro 解锁直接通过 Google Play 计费处理。Northfield Software LTD 从不接收或存储您的支付卡详细信息。

## 5. 数据删除与联系方式
您随时可以在设备上本地删除任何单元、在设置中退出登录，或通过联系 `maanindersinghsidhu@gmail.com` 请求删除云端记录。
