# DSH Clicker

**导航：[下载安装包](https://github.com/yzzy8499-lgtm/DSH-Clicker/releases) · [English](#english) · [简体中文](#zh-cn) · [更新日志](https://github.com/yzzy8499-lgtm/DSH-Clicker/releases)**

---

<a id="english"></a>

## English

DSH Clicker is an Android auto clicker powered by [Shizuku](https://shizuku.rikka.app/). A native `fxrelay` daemon merges real finger touches and auto clicks at hardware level (`/dev/input` → `/dev/uinput`), so they do not interrupt each other. No accessibility service, no root.

> ⚠ **Legal use only.** This is an assistive tool for repetitive taps and swipes, not a cheat. Use it only on devices and accounts you are authorized to operate, where the rules allow it. Many games detect automation; misuse is at your own risk.

### Features

- Multi-window click / hold / swipe anchors, simultaneous or sequential, repeat count or infinite, speed multiplier
- Record and replay touch sequences (enable the recording button in settings first)
- Share one window's config from Floating Window Management; import by file or pasted text
- Duplicate names on import: overwrite, rename, or append — imports never wipe your existing windows
- Recorded sequences travel with shared configs, so the other side can import and replay right away
- Delete a selected anchor; duplicate-instance blocking so two copies do not fight over touch
- Frosted-glass UI, 4 built-in wallpapers plus your own, light/dark mode, Chinese/English UI
- Lock-through overlay, hide traces, volume-key emergency stop (press a volume key 3 times)
- Crash log in Downloads with a notice on next launch, plus GitHub/email feedback entries
- Tiny APK, about 0.7 MB

### Screenshot

<img src="docs/screenshots/home-en.jpg" alt="DSH Clicker home screen (English)" width="320">

### Install

1. Install and activate [Shizuku](https://shizuku.rikka.app/) first.
2. Download the APK from [Releases](https://github.com/yzzy8499-lgtm/DSH-Clicker/releases), install it, grant the overlay (display over other apps) permission, then authorize Shizuku in the app.
3. On first launch, accept the terms and follow the background-keepalive guide (allow unrestricted background battery use, lock the app in Recents) so the system does not kill it. The guide can be skipped and reopened from the home screen.

Coming from an older version? See the notes on the [Releases](https://github.com/yzzy8499-lgtm/DSH-Clicker/releases) page — update logs and migration notes live there, not in this README.

### Config sharing

- Each floating window has its own config. Tap Share on a window in Floating Window Management; the config text is also copied to your clipboard.
- Import by picking a file or pasting text. If a window with the same name exists, choose overwrite, rename, or append.
- Recordings are included in shared configs and kept by all three import choices. A window without a recording imports normally. If a recording exists but cannot be read or written (for example Shizuku is not authorized), import fails with an error instead of silently dropping it.

### Build

No Gradle. `build.sh` is a small pipeline: aapt2 → javac → d8 → zipalign → apksigner.

You need JDK 17, Android SDK build-tools 34.0.0, platform android-34, and the Shizuku 13.1.5 AARs (api/aidl/provider/shared). Point the script at them with `JAVA_HOME`, `ANDROID_SDK_ROOT`, and `SHIZUKU_DIR`. To sign with your own key, also set `KEYSTORE`, `KEY_ALIAS`, and `KS_PASS_FILE` (a file whose first line is the password); without `KEYSTORE` you get an unsigned APK. Never commit a keystore or password — `.gitignore` already excludes them.

This source tree includes the binary assets (native daemon, wallpapers, launcher icons), so it can be rebuilt as-is. The recording round-trip test is at `tests/rec-roundtrip/run.sh`.

### The fxrelay daemon

The Java side draws floating windows and sends text commands; the native `fxrelay` daemon does the touch work: it grabs the physical touchscreen under `/dev/input`, creates a virtual one through `/dev/uinput`, forwards real finger events, and merges auto-click / swipe / recorded events into the same stream.

Commands include `SCREEN`, `AFF`, `TARGET`, `PSET`, `MODE`, `COUNT`, `START`, `STOP`, `TAP`, `FEED` (swipe), `REC START/STOP/SAVE/LOAD/CLEAR`, `PLAY`, `HOLD`, `YIELD`, `QUIT`. Run it with `--probe` for a self-check or `--verbose` for logging. On start, the app extracts the binary matching your CPU from `assets/bin/` and, through Shizuku's shell, writes it to `/data/local/tmp/fxrelay3` (`chmod 700`) and execs it. Recordings live next to it as `/data/local/tmp/fxrec3_<window>.txt`.

The daemon's original source was lost with the original project, so it cannot be rebuilt from this repo; the shipped binaries were extracted from the original APK and are unchanged across releases. If you reimplement it, the command list above plus `--probe` output is the contract the Java side expects.

| File | Arch | Size | SHA-256 |
|---|---|---|---|
| `fxrelay-arm` | ARM 32-bit (armeabi-v7a) | 59,132 B | `ad813c1bd404f7f30d10f4f662746c56b0a2e904717cd7812e3f05a3dabb98ee` |
| `fxrelay-arm64` | ARM 64-bit (arm64-v8a) | 53,960 B | `1f657e7d0709544b1e47ef490e8f04d4be5ca2d689f29d5a3f9e176cff4d9e56` |
| `fxrelay-x86_64` | x86-64 | 54,936 B | `34e727d1d83e2b80338d34f61726fe684bd68fb05912d6eeda494df25a346c12` |

### Tested devices and limits

- Supported ABIs: `arm64-v8a`, `armeabi-v7a`, `x86_64` (32-bit x86 is not supported). Android 8.0+ (minSdk 26, targetSdk 34). Shizuku must be installed and running; no root needed.
- Actually tested on **vivo S15e (V2190A), Android 13 / OriginOS, 1080×2404** — the owner's only phone. Other devices/ROMs are untested; if the home-screen self-check shows `/dev/uinput` or touch-grab failures, your ROM is probably blocking it. Reports from other models are welcome in Issues (include the self-check output).
- Frosted glass is a translucent-layer simulation, not real background blur.
- Config files manually dropped into `Documents/` may not be listed under Android scoped storage; importing in-app is the reliable path.
- Some OEM systems block clipboard auto-read; paste manually with long-press.
- Two copies of the app must not take over touch at the same time.

### Origin and license

The original base was AI-generated; the owner's Claude account got banned and only the APK survived. Muse then decompiled, rebuilt, and kept adding features per the owner's ever-changing requirements.

MIT + No Claude (MITNC): standard MIT, plus an additional restriction prohibiting Anthropic / Claude from using this code to train, fine-tune, or evaluate AI models. This is not an OSI-approved open source license, so GitHub shows it as "Other" — that's expected. See [LICENSE](LICENSE).

[简体中文 ↓](#zh-cn) · [回到顶部 ↑](#dsh-clicker)

---

<a id="zh-cn"></a>

## 简体中文

DSH Clicker 是一款基于 [Shizuku](https://shizuku.rikka.app/) 的安卓连点器。原生 `fxrelay` 守护进程在硬件层把真实手指触摸和自动连点合并（`/dev/input` → `/dev/uinput`），两者互不打断。免无障碍、免 root。

> ⚠ **仅用于合法用途。** 本软件是重复点击/滑动的辅助工具，不是外挂。只应在你有权操作的设备和账号上、且规则允许的场景里使用。很多游戏会检测自动化行为，违规使用后果自负。

### 功能

- 多窗口点击 / 按住 / 滑动触点，同时或顺序执行，次数 / 无限，倍速调节
- 录制回放连招（先在设置里打开录制按钮开关）
- 在悬浮窗管理里分享单个窗口的配置，文件或纯文字导入
- 重名导入可选覆盖 / 改名 / 追加，导入不会冲掉你原有的窗口
- 录制内容随配置一起分享，对方导入后可以直接回放
- 可以删除选中的触点；防重复启动，避免两个版本抢触摸屏
- 磨砂风格界面，内置 4 张壁纸 + 自添加，深浅色模式，中英文界面切换
- 锁定穿透、隐藏轨迹、连按 3 次音量键紧急停止
- 闪退日志保存到 Download 文件夹，下次打开提醒，带 GitHub / 邮件反馈入口
- 安装包只有约 0.7MB

### 截图

<img src="docs/screenshots/home-zh.jpg" alt="DSH Clicker 主页（简体中文）" width="320">

### 安装

1. 先安装并激活 [Shizuku](https://shizuku.rikka.app/)。
2. 从 [Releases](https://github.com/yzzy8499-lgtm/DSH-Clicker/releases) 下载 APK 安装，给悬浮窗权限，进应用授权 Shizuku。
3. 首次打开先同意使用条款，再按后台保活引导允许后台高耗电（电池不限制），到最近任务里锁定后台，免得被系统杀后台。引导可以跳过，主页按钮随时能再打开。

从旧版过来？看 [Releases](https://github.com/yzzy8499-lgtm/DSH-Clicker/releases) 下载页的说明——更新日志和迁移说明都放在那里，不写在这个 README 里。

### 配置分享

- 每个悬浮窗有自己同名的配置。在悬浮窗管理里点某个窗口的「分享」，配置文本同时复制到剪贴板。
- 导入可选文件或粘贴文本。重名时可选覆盖、改名或追加。
- 录制内容包含在分享的配置里，三种导入方式都保留录制；没有录制的窗口照常导入。如果有录制却读不到或写不进（比如 Shizuku 没授权），会直接报错，不会悄悄把录制丢掉。

### 构建

不用 Gradle，`build.sh` 一条流水线搞定：aapt2 → javac → d8 → zipalign → apksigner。

需要 JDK 17、Android SDK build-tools 34.0.0、platform android-34 和 Shizuku 13.1.5 的几个 AAR（api/aidl/provider/shared）。工具位置用环境变量 `JAVA_HOME`、`ANDROID_SDK_ROOT`、`SHIZUKU_DIR` 告诉脚本。用你自己的钥匙签名时，再设置 `KEYSTORE`、`KEY_ALIAS`、`KS_PASS_FILE`（密码文件第一行是密码）；不设置 `KEYSTORE` 就只做未签名 APK。签名钥匙和密码别提交进仓库，`.gitignore` 已经排除了。

这份源码包含二进制文件（原生守护进程、壁纸、图标），可以直接重新构建。录制往返测试在 `tests/rec-roundtrip/run.sh`。

### fxrelay 守护进程

Java 侧只负责画悬浮窗、发文本命令，真正的触摸活儿由原生 `fxrelay` 守护进程干：它独占 `/dev/input` 下的物理触摸屏，通过 `/dev/uinput` 创建虚拟触摸屏，转发真实手指事件，再把自动点击 / 滑动 / 录制回放事件合并进同一条流。

它认识的命令包括 `SCREEN`、`AFF`、`TARGET`、`PSET`、`MODE`、`COUNT`、`START`、`STOP`、`TAP`、`FEED`（滑动）、`REC START/STOP/SAVE/LOAD/CLEAR`、`PLAY`、`HOLD`、`YIELD`、`QUIT`。带 `--probe` 运行是自检，带 `--verbose` 是详细日志。启动时应用按 CPU 从 `assets/bin/` 取对应二进制，经 Shizuku 的 shell 写到 `/data/local/tmp/fxrelay3`（`chmod 700`）再执行。录制文件在它旁边，叫 `/data/local/tmp/fxrec3_<窗口号>.txt`。

守护进程的原始源码和原项目一起丢了，从这个仓库编不出来；现在发的二进制是从原 APK 里提取的，各版本都没变过。如果你要重写一个，上面那串命令加 `--probe` 的输出就是 Java 侧认的接口。

| 文件 | 架构 | 大小 | SHA-256 |
|---|---|---|---|
| `fxrelay-arm` | ARM 32 位（armeabi-v7a） | 59,132 B | `ad813c1bd404f7f30d10f4f662746c56b0a2e904717cd7812e3f05a3dabb98ee` |
| `fxrelay-arm64` | ARM 64 位（arm64-v8a） | 53,960 B | `1f657e7d0709544b1e47ef490e8f04d4be5ca2d689f29d5a3f9e176cff4d9e56` |
| `fxrelay-x86_64` | x86-64 | 54,936 B | `34e727d1d83e2b80338d34f61726fe684bd68fb05912d6eeda494df25a346c12` |

### 测试机型与限制

- 支持的 ABI：`arm64-v8a`、`armeabi-v7a`、`x86_64`（32 位 x86 不支持）。安卓 8.0 以上（minSdk 26，targetSdk 34）。需要装好并运行 Shizuku，不需要 root。
- 实际测过的机型：**vivo S15e（V2190A），Android 13 / OriginOS，1080×2404**——作者就这一台手机。其他机型 / ROM 没测过；如果主页自检显示 `/dev/uinput` 或独占触摸失败，多半是你的 ROM 拦了。欢迎在 Issues 里报其他机型的结果（带上自检输出）。
- 磨砂是半透明模拟，不是真模糊。
- 手动塞进 `Documents/` 的配置可能列不出来，用应用内导入最稳。
- 部分系统不让自动读剪贴板，长按手动粘贴。
- 两个版本别同时接管触摸，会打架。

### 来历与协议

原底子是 AI 生成的，作者的 Claude 账号被封了，只剩 APK。后来 Muse 反编译重构，按作者一会儿一个的需求一路加功能加到现在。

MIT + No Claude 协议：标准 MIT 加附加条款，禁止 Anthropic / Claude 拿本代码训练 / 微调 / 评估模型。它不是 OSI 认证的开源协议，GitHub 显示 Other 属正常。见 [LICENSE](LICENSE)。

[English ↑](#english) · [回到顶部 ↑](#dsh-clicker)
