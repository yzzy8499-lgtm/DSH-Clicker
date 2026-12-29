# DSH Clicker

[English](#english) | [简体中文](#zh-cn)

---

<a id="english"></a>

## English

> Most of this app was built by Muse (the AI). The human owner mostly showed up at 2am, changed the requirements five times in ten minutes, and said "you figure it out."

An Android auto clicker powered by [Shizuku](https://shizuku.rikka.app/), with hardware-level touch merging via a native `fxrelay` daemon (`/dev/input` → `/dev/uinput`), so your real fingers and the auto clicks don't interrupt each other. No accessibility service, no root.

### Features

- Multi-window click / hold / swipe anchors, simultaneous or sequential, repeat count or infinite, speed multiplier
- Record & replay touch sequences (the recording button only appears when you enable it in settings — because someone kept tapping it by accident)
- Config sharing: share a window's config from Floating Window Management, import by file or pasted text, duplicate names prompt for rename, and imports are appended without wiping your existing windows
- Recorded touch sequences travel with shared configs now, so the other side can import and replay them directly
- Frosted-glass UI (frost & edge-mapping adjustable), 4 built-in wallpapers + add your own (unlimited), light/dark mode
- Chinese / English UI toggle
- Tiny APK: about 0.7 MB — smaller than a single photo
- Lock-through overlay, hide traces, volume-key emergency stop (press a volume key 3 times)

### Screenshots

<!-- TODO: screenshots -->

### Install

1. Install and activate [Shizuku](https://shizuku.rikka.app/) first.
2. Install the APK from Releases, grant the overlay (display over other apps) permission, then authorize Shizuku in the app.
3. Optional but recommended: tap "Allow background high power usage" so the system doesn't kill it.

### How config sharing works

- Each floating window has its own config, named after the window. Tap Share on a window in Floating Window Management — the config text is also copied to your clipboard.
- Import by picking a file or pasting text. The config name travels with it, duplicates ask you to rename, and imported windows are added alongside your existing ones instead of replacing them.
- Recorded touch sequences are included in shared configs: share a recorded combo and the other side can import it and replay it right away.

### Build

No Gradle. The build is a small shell pipeline (`build.sh`): aapt2 → javac → d8 → zipalign → apksigner.
You need JDK 17, Android SDK build-tools (aapt2/d8/zipalign/apksigner), `android.jar` (API 34), and the Shizuku AARs (api/aidl/provider/shared). See the `build.sh` header for paths and signing env vars. Never commit your keystore.

Note: binary assets (the native `fxrelay` daemon, wallpapers, launcher icons) are not in this repo snapshot; grab the APK from Releases for a ready-to-run build.

### Known limitations

- Frosted glass is a translucent-layer simulation, not real background blur (real blur lags on low-end phones).
- Config files manually dropped into `Documents/` may not be listed under Android scoped storage; importing in-app is the reliable path.
- Some OEM systems (looking at you, vivo) block clipboard auto-read; paste manually with long-press.
- Two copies of the app must not take over touch at the same time.

### Origin

The original base was AI-generated (the owner's Claude account got banned and only the APK survived — yes, really). Muse then decompiled, rebuilt, and kept adding features per the owner's ever-changing requirements.

### License

MIT + No Claude (MITNC): standard MIT, plus an additional restriction prohibiting Anthropic / Claude from using this code to train, fine-tune, or evaluate AI models. This is not an OSI-approved open source license, so GitHub shows it as "Other" — that's expected. See [LICENSE](LICENSE).

Use at your own risk. Respect the terms of the apps/games you use it with.

---

<a id="zh-cn"></a>

## 简体中文

> 本软件大部分是 Muse（AI）弄的。人类作者的主要贡献是凌晨两点改需求、十分钟改五版，然后说「你看着办」。

一款基于 [Shizuku](https://shizuku.rikka.app/) 的安卓连点器，原生 `fxrelay` 守护进程做硬件级触摸合流（`/dev/input` → `/dev/uinput`），正常触屏和自动连点互不打断。免无障碍、免 root。

### 功能

- 多窗口点击/按住/滑动触点，同时或顺序执行，次数/无限，倍速调节
- 录制回放连招（录制按钮要进设置打开开关才出现，因为某人老误触）
- 配置分享：在悬浮窗管理里分享某个窗口的配置，文件或纯文字导入，重名弹窗改名，导入是追加的，不会冲掉你原有的窗口
- 录制内容现在随配置一起分享，对方导入后可以直接回放
- 磨砂风格（磨砂/边缘映射可调），内置 4 张壁纸 + 自添加不限张数，深浅色模式
- 中文 / 英文界面切换
- 安装包只有约 0.7MB，比一张照片还小
- 锁定穿透、隐藏轨迹、连按 3 次音量键紧急停止

### 截图

<!-- 待补截图 -->

### 安装

1. 先安装并激活 [Shizuku](https://shizuku.rikka.app/)。
2. 从 Releases 装 APK，给悬浮窗权限，进应用授权 Shizuku。
3. 建议点「允许后台高耗电」，免得被系统杀后台。

### 配置分享玩法

- 每个悬浮窗有自己同名的配置。在悬浮窗管理里点某个窗口的「分享」，配置文本同时复制到剪贴板。
- 导入可选文件或粘贴文本，名字一起导入，重名会让你改名，导入的窗口是加进现有列表，不会替换掉原来的。
- 录制内容包含在分享的配置里：把录好的连招分享出去，对方导入就能直接回放。

### 构建

不用 Gradle，`build.sh` 一条流水线搞定：aapt2 → javac → d8 → zipalign → apksigner。需要 JDK 17、Android build-tools（aapt2/d8/zipalign/apksigner）、API 34 的 `android.jar` 和 Shizuku 的几个 AAR（api/aidl/provider/shared）。路径和签名环境变量看 `build.sh` 头部说明。签名钥匙别提交进仓库。

注：原生守护进程、壁纸、图标等二进制文件不在仓库快照里，要现成能跑的去 Releases 下 APK。

### 已知限制

- 磨砂是半透明模拟，不是真模糊（真模糊低端机卡）。
- 手动塞进 `Documents/` 的配置可能列不出来，用应用内导入最稳。
- 部分系统（说的就是 vivo）不让自动读剪贴板，长按手动粘贴。
- 两个版本别同时接管触摸，会打架。

### 来历

原底子是 AI 生成的（作者的 Claude 账号被封了，只剩 APK，真的）。后来 Muse 反编译重构，按作者一会儿一个的需求一路加功能加到现在。

### 协议

MIT + No Claude 协议：标准 MIT 加附加条款，禁止 Anthropic/Claude 拿本代码训练/微调/评估模型。它不是 OSI 认证的开源协议，GitHub 显示 Other 属正常。见 [LICENSE](LICENSE)。

自担风险，遵守你所用应用/游戏的规则。

[回到英文版](#english)
