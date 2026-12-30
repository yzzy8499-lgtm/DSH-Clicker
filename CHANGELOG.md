# Changelog / 更新记录

## 1.7 (versionCode 9) — 2026-12-30

### 简体中文

这是从仓库 1.6 源码对照原 1.7 APK 恢复、并在主人手机上测试通过的发行版。应用名是 **DSH Clicker**。

**安装与签名（重要）**

- 包名改为 `com.fx.relay.coexist3`，使用新签名证书 **DSH Clicker III**（SHA-256 指纹 `25:CF:50:5C:BC:66:CB:DB:0E:30:4F:0F:B6:F1:A6:0F:23:E1:83:C3:17:8F:7F:DC:BC:3D:FD:E4:C9:2F:64:48`）。
- 旧签名钥匙已丢失，本版不能覆盖升级旧的 coexist2 版；新包名可以和旧版同时安装，桌面上可能有两个同名图标。
- 不要同时运行两个版本：先停旧版再开新版。新版启动时也会检测旧版/重复实例并阻止重复启动。
- 配置迁移：在旧版悬浮窗管理里逐个分享窗口，再在本版导入；录制操作会随配置一起分享。

**功能变更（1.6 → 1.7）**

- 单窗口配置分享移到悬浮窗管理；导入重名可选覆盖、改名或追加，追加不会清空已有窗口；导入文本超过 16 MB 会拒绝，无窗口或 30 个窗口已满时会提醒。
- **分享配置带录制**：每个窗口的分享 JSON 带 Base64 `rec` 字段（与原 1.7 格式相同），导入时写回录制文件并设置 `hasRec`；覆盖、改名、追加都保留录制，没有录制也能正常导入；有录制却读不到/写不进时会报错，不会悄悄丢录制。
- 新增滑动触点：滑动时长、起点/终点标记与连线、多个滑动同时或顺序执行。
- 可以删除选中的触点，不只是最后一个。
- 防重复实例/重复守护进程启动。
- 新增闪退日志（保存到 Download 文件夹，下次打开提醒）和 GitHub/邮件反馈入口。
- 首次打开有使用条款与后台保活/电池引导，可跳过；重复点图标不会打开多个主页。
- 触摸守护进程部署名改为 `/data/local/tmp/fxrelay3`，录制文件改为 `/data/local/tmp/fxrec3_<窗口号>.txt`，与旧版文件分开。守护进程二进制本身与旧版相同，未修改。
- 补齐仓库里缺失的二进制文件：3 个 `fxrelay` 守护进程、4 张内置壁纸、启动图标；删除已不用的 `ConfigShareActivity`、`ConfigFiles`、`LastScreen`。
- 构建脚本改为通过环境变量传工具路径和签名信息（`JAVA_HOME`、`ANDROID_SDK_ROOT`、`SHIZUKU_DIR`、`KEYSTORE`、`KEY_ALIAS`、`KS_PASS_FILE`）；钥匙和密码不入库，`.gitignore` 已排除。
- 新增录制分享往返测试 `tests/rec-roundtrip/run.sh`：导出带录制，追加/改名/覆盖导入后录制字节一致，无录制导入不报错。

**测试与限制**

- 已在主人手机上测试通过；其他机型/新版安卓未全面测试，欢迎带自检结果反馈。
- minSdk 26（Android 8.0），targetSdk 34；需要 Shizuku，不需要 root 或无障碍。

### English

This is the 1.7 release recovered from the repository's 1.6 source against the original 1.7 APK, and tested on the owner's phone. The app name is **DSH Clicker**.

**Install & signing (important)**

- Package name is now `com.fx.relay.coexist3`, signed with the new **DSH Clicker III** certificate (SHA-256 fingerprint `25:CF:50:5C:BC:66:CB:DB:0E:30:4F:0F:B6:F1:A6:0F:23:E1:83:C3:17:8F:7F:DC:BC:3D:FD:E4:C9:2F:64:48`).
- The old signing key was lost, so this build cannot update-install over the old coexist2 build; the new package name lets it install alongside the old one, so two same-name icons may appear.
- Never run both copies at once: stop the old one before starting this one. This build also detects the old copy / duplicate instances and blocks duplicate starts.
- Migration: share each window from Floating Window Management in the old version, then import it here; recorded operations travel with the shared config.

**Changes (1.6 → 1.7)**

- Per-window config sharing moved into Floating Window Management; duplicate-name imports offer overwrite, rename, or append, and append does not wipe existing windows. Imports over 16 MB are rejected, with warnings when there are no windows or all 30 window slots are full.
- **Recordings travel with shared configs**: each window's shared JSON carries a Base64 `rec` field (same format as the original 1.7), import writes the recording back and sets `hasRec`; overwrite, rename, and append all keep the recording, windows without recordings import normally, and an unreadable/unwritable recording fails with an error instead of being silently dropped.
- Swipe anchors: swipe duration, start/end markers with connecting line, simultaneous or sequential execution.
- Delete a selected anchor, not only the last one.
- Duplicate-instance / duplicate-daemon start blocking.
- Crash log saved to Downloads with a notice on next launch, plus GitHub/email feedback entries.
- First-launch terms and background-keepalive/battery guide (skippable); reopening the app does not stack multiple home screens.
- Daemon deployment renamed to `/data/local/tmp/fxrelay3` and recordings to `/data/local/tmp/fxrec3_<window>.txt`, separate from the old version's files. The daemon binaries themselves are unchanged from earlier versions.
- Restored binary assets missing from the repo: the three `fxrelay` daemon binaries, 4 built-in wallpapers, and launcher icons; removed the unused `ConfigShareActivity`, `ConfigFiles`, and `LastScreen`.
- Build script takes tool paths and signing info from the environment (`JAVA_HOME`, `ANDROID_SDK_ROOT`, `SHIZUKU_DIR`, `KEYSTORE`, `KEY_ALIAS`, `KS_PASS_FILE`); keys and passwords are never committed and are excluded by `.gitignore`.
- Added the recording round-trip test `tests/rec-roundtrip/run.sh`: export with a recording, then append/rename/overwrite imports keep the recording byte-for-byte, and no-recording imports succeed.

**Testing & limits**

- Tested on the owner's phone; other devices and newer Android versions are not fully tested — reports with self-check output are welcome.
- minSdk 26 (Android 8.0), targetSdk 34; Shizuku required, no root or accessibility service.

## 1.6

- Previous public source release in this repository (package `com.fx.relay.coexist2`).
- 上一个公开源码版本（包名 `com.fx.relay.coexist2`）。
