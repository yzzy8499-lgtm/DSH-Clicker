# DSH Clicker

[English](#english) | [简体中文](#简体中文)

<a id="english"></a>

> Most of this app was built by Muse (the AI). The human owner mostly showed up at 2am, changed the requirements five times in ten minutes, and said "you figure it out."
>
> 本软件大部分是 Muse（AI）弄的。人类作者的主要贡献是凌晨两点改需求、十分钟改五版，然后说「你看着办」。

An Android auto clicker powered by [Shizuku](https://shizuku.rikka.app/), with hardware-level touch merging via a native `fxrelay` daemon (`/dev/input` → `/dev/uinput`), so your real fingers and the auto clicks don't interrupt each other. No accessibility service, no root.

一款基于 Shizuku 的安卓连点器，原生守护进程做硬件级触摸合流，正常触屏和自动连点互不打断。免无障碍、免 root。

## Features / 功能

- Multi-window click / hold anchors, simultaneous or sequential, repeat count or infinite, speed multiplier
  多窗口点击/按住锚点，同时或顺序执行，次数/无限，倍速调节
- Record & replay touch sequences (recording button only appears when you enable it in settings — because someone kept tapping it by accident)
  录制回放连招（录制按钮要进设置打开开关才出现，因为某人老误触）
- Config sharing: configs live in `Documents/DSH连点器/`, share/delete/rename/multi-select, import by file or pasted text, duplicate names prompt for rename
  配置分享：配置放在 `Documents/DSH连点器/`，分享/删除/重命名/多选，文件或纯文字导入，重名弹窗改名
- Frosted-glass UI (frost & edge-mapping adjustable), 4 built-in wallpapers + add your own (unlimited), light/dark mode
  磨砂风格（磨砂/边缘映射可调），内置 4 张壁纸 + 自添加不限张数，深浅色模式
- Chinese / English UI toggle （中文 / EN)
- Tiny APK: about 0.7 MB (~727 KB, v1.5 is 744,250 bytes) — smaller than a single photo
  安装包只有约 0.7MB（700多KB，v1.5 为 744,250 字节），比一张照片还小
- Lock-through overlay, hide traces, volume-key emergency stop (press volume 3 times)
  锁定穿透、隐藏轨迹、连按 3 次音量键紧急停止

## Screenshots / 截图

<!-- TODO: screenshots / 待补截图 -->

## Install / 安装

1. Install and activate [Shizuku](https://shizuku.rikka.app/) first.
   先安装并激活 Shizuku。
2. Install the APK from Releases, grant overlay (display over other apps) permission, then authorize Shizuku in the app.
   从 Releases 装 APK，给悬浮窗权限，进应用授权 Shizuku。
3. Optional but recommended: tap "Allow background high power usage" so the system doesn't kill it.
   建议点「允许后台高耗电」，免得被系统杀后台。

## How config sharing works / 配置分享玩法

- Every config is a JSON file in `Documents/DSH连点器/`. Share one from the Config Sharing page — the text is also copied to your clipboard.
  每个配置是 `Documents/DSH连点器/` 里的一个 JSON。在配置分享页分享，文本同时复制到剪贴板。
- Import by picking a file or pasting text. The config name travels with it; duplicates ask you to rename.
  导入可选文件或粘贴文本，名字一起导入，重名会让你改名。
- Recorded touch sequences are **not** included in shared configs — re-record after importing.
  录制内容不随配置走，导入后需重新录。

## Build / 构建

No Gradle. The build is a small shell pipeline (`build.sh`): aapt2 → javac → d8 → zipalign → apksigner.
You need JDK 17, Android SDK build-tools (aapt2/d8/zipalign/apksigner), `android.jar` (API 34), and the Shizuku AARs (api/aidl/provider/shared). See `build.sh` header for paths and signing env vars. Never commit your keystore.

不用 Gradle，`build.sh` 一条流水线搞定。需要 JDK 17、Android build-tools、API 34 的 android.jar 和 Shizuku 的几个 AAR。签名钥匙别提交进仓库。

Note: binary assets (native `fxrelay` daemon, wallpapers, launcher icons) are not in this repo snapshot; grab the APK from Releases for a ready-to-run build.

注：原生守护进程、壁纸、图标等二进制文件不在仓库快照里，要现成能跑的去 Releases 下 APK。

## Known limitations / 已知限制

- Frosted glass is a translucent-layer simulation, not real background blur (real blur lags on low-end phones).
  磨砂是半透明模拟，不是真模糊（真模糊低端机卡）。
- Config files manually dropped into `Documents/` may not be listed under Android scoped storage; importing in-app is the reliable path.
  手动塞进 Documents 的配置可能列不出来，用应用内导入最稳。
- Some OEM systems (looking at you, vivo) block clipboard auto-read; paste manually with long-press.
  部分系统（说的就是 vivo）不让自动读剪贴板，长按手动粘贴。
- Two copies of the app must not take over touch at the same time.
  两个版本别同时接管触摸，会打架。

## Origin / 来历

The original base was AI-generated (the owner's Claude account got banned and only the APK survived — yes, really). Muse then decompiled, rebuilt, and kept adding features per the owner's ever-changing requirements.

原底子是 AI 生成的（作者的 Claude 账号被封了，只剩 APK，真的）。后来 Muse 反编译重构，按作者一会儿一个的需求一路加功能加到现在。

## License / 协议

MIT + No Claude (MITNC): standard MIT, plus an additional restriction prohibiting Anthropic / Claude from using this code to train, fine-tune, or evaluate AI models. This is not an OSI-approved open source license, so GitHub shows it as "Other" — that's expected. See [LICENSE](LICENSE).

MIT + No Claude 协议：标准 MIT 加附加条款，禁止 Anthropic/Claude 拿本代码训练/微调/评估模型。它不是 OSI 认证的开源协议，GitHub 显示 Other 属正常。见 [LICENSE](LICENSE)。

Use at your own risk. Respect the terms of the apps/games you use it with.
自担风险，遵守你所用应用/游戏的规则。


---

<a id="简体中文"></a>

## 简体中文

本软件大部分是 Muse（AI）弄的。人类作者的主要贡献是凌晨两点改需求、十分钟改五版，然后说「你看着办」。

一款基于 Shizuku 的安卓连点器，原生守护进程做硬件级触摸合流，正常触屏和自动连点互不打断。免无障碍、免 root。功能、安装、配置分享、构建与已知限制见上方各节的中文说明（每节英文下都有中文）。

安装包只有约 0.7MB（700多KB，v1.5 为 744,250 字节），比一张照片还小。

协议：MIT + No Claude，禁止 Anthropic/Claude 拿本代码训练/微调/评估模型，GitHub 显示 Other 属正常。见 [LICENSE](LICENSE)。

[Back to English](#english)
