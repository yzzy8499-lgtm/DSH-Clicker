# DSH Clicker

## 1.7 发行版

- 版本：1.7（versionCode 9），包名 `com.fx.relay.coexist3`，应用名「DSH Clicker」。
- 这是按仓库 1.6 源码对照原 1.7 APK 恢复的版本：单窗口分享、重名覆盖/改名/追加导入、滑动点、删除选中触点、防重复启动、闪退日志与反馈入口、首次条款与后台保活引导等都在。
- **分享配置必须带录制**：单窗口分享导出的 JSON 在每个窗口里带 Base64 的 `rec` 字段（与原 1.7 格式相同），导入时写回录制文件并设置 `hasRec`；覆盖、改名、追加都保留录制。没有录制的配置照常导入。有录制却读不到/写不进时（例如 Shizuku 没授权）会直接报错，不会悄悄丢录制。
- 新签名证书：CN=DSH Clicker III，SHA-256 指纹 `25:CF:50:5C:BC:66:CB:DB:0E:30:4F:0F:B6:F1:A6:0F:23:E1:83:C3:17:8F:7F:DC:BC:3D:FD:E4:C9:2F:64:48`。钥匙文件和密码不在源码里，永远不要提交到 Git。
- 共存方式：新包名，所以能和手机上已装的旧版（coexist2）同时安装；但签名不同，不能覆盖升级旧版。触摸小帮手部署为 `/data/local/tmp/fxrelay3`，录制文件为 `/data/local/tmp/fxrec3_<窗口号>.txt`，和旧版文件分开。**可以同时装，但不要同时开两个连点**：两个版本都会接管触摸屏，先停旧版再开新版（新版启动时也会检测旧版进程并阻止重复启动）。
- 配置迁移：在旧版悬浮窗管理里分享每个窗口（录制会一起带上），在本版里导入即可；重名时选覆盖、改名或追加。
- 构建：需要 JDK 17、Android SDK build-tools 34.0.0、platform android-34、Shizuku 13.1.5 AAR（api/aidl/provider/shared）。`./build.sh` 默认用 `~/workspace/tools/` 下的工具；签名时用环境变量传 `KEYSTORE`、`KEY_ALIAS`、`KS_PASS_FILE`（密码文件第一行是密码），不要把密码写进脚本。
- 录制往返测试：`tests/rec-roundtrip/run.sh`（需要 org.json jar，见脚本注释），覆盖导出带录制、追加/改名/覆盖导入字节一致、无录制导入不报错。
- 测试状态：已在主人手机上测试通过；其他机型和新版安卓仍欢迎反馈自检结果。完整变更见 [CHANGELOG.md](CHANGELOG.md)。

---


<a id="english"></a>

## English

> Most of this app was built by Muse (the AI). The human owner mostly showed up at 2am, changed the requirements five times in ten minutes, and said "you figure it out."

An Android auto clicker powered by [Shizuku](https://shizuku.rikka.app/), with hardware-level touch merging via a native `fxrelay` daemon (`/dev/input` → `/dev/uinput`), so your real fingers and the auto clicks don't interrupt each other. No accessibility service, no root.

> ⚠ **Legal use only.** Follow the rules of the target app/game — many games detect automation, and misuse is at your own risk.
>
> **Intended use:** this is an assistive tool for repetitive taps/swipes, not a cheat. Use it only on devices and accounts you are authorized to operate, where the rules allow it; never for cheating, farming, or bypassing platform limits.

### Version 1.7 release notes

- Version **1.7** (versionCode 9), package `com.fx.relay.coexist3`, app name **DSH Clicker** (no extra suffix).
- This release is signed with the new **DSH Clicker III** certificate (SHA-256 fingerprint `25:CF:50:5C:BC:66:CB:DB:0E:30:4F:0F:B6:F1:A6:0F:23:E1:83:C3:17:8F:7F:DC:BC:3D:FD:E4:C9:2F:64:48`). The old signing key was lost, so this build **cannot update-install over the old coexist2 build**; because the package name is new, it can be installed alongside it. Never run both copies at the same time — stop the old one before starting this one. Two same-name icons may appear on the home screen.
- Migration: in the old version, share each window from Floating Window Management (its recording is included), then import it here and choose overwrite, rename, or append if the name already exists.
- See [CHANGELOG.md](CHANGELOG.md) for the full 1.6 → 1.7 change list.

### Features

- Multi-window click / hold / swipe anchors, simultaneous or sequential, repeat count or infinite, speed multiplier
- Record & replay touch sequences (the recording button only appears when you enable it in settings — because someone kept tapping it by accident)
- Config sharing: share a window's config from Floating Window Management, import by file or pasted text, duplicate names offer overwrite / rename / append, and imports are appended without wiping your existing windows
- Recorded touch sequences travel with shared configs now, so the other side can import and replay them directly
- Frosted-glass UI (frost & edge-mapping adjustable), 4 built-in wallpapers + add your own (unlimited), light/dark mode
- Chinese / English UI toggle
- Tiny APK: about 0.7 MB — smaller than a single photo
- Delete a selected anchor, not only the last one; duplicate-instance blocking so two copies do not fight over touch
- Crash log saved to Downloads with a notice on next launch, plus GitHub/email feedback entries
- First-launch terms and background-keepalive guide (skippable)
- Lock-through overlay, hide traces, volume-key emergency stop (press a volume key 3 times)

### Screenshots

<!-- TODO: screenshots -->

### Install

1. Install and activate [Shizuku](https://shizuku.rikka.app/) first.
2. Install the APK from Releases, grant the overlay (display over other apps) permission, then authorize Shizuku in the app. Coming from the old coexist2 build? Install this beside it (it will not update over it), stop the old copy first, then migrate configs by sharing each window from the old version and importing here.
3. On first launch, accept the terms and follow the background-keepalive guide to allow unrestricted background battery use — do that, and lock the app in Recents, so the system doesn't kill it. Skipping the guide is fine; the home-screen button can open it later.

### How config sharing works

- Each floating window has its own config, named after the window. Tap Share on a window in Floating Window Management — the config text is also copied to your clipboard.
- Import by picking a file or pasting text. The config name travels with it, if a window with the same name exists you choose overwrite, rename, or append, and imported windows are added alongside your existing ones instead of replacing them.
- Recorded touch sequences are included in shared configs: share a recorded combo and the other side can import it and replay it right away. Overwrite, rename, and append imports all keep the recording; a window without a recording imports normally. If a recording exists but cannot be read or written (for example Shizuku is not authorized), import fails with an error instead of silently dropping it.

### Build

No Gradle. The build is a small shell pipeline (`build.sh`): aapt2 → javac → d8 → zipalign → apksigner.
You need JDK 17, Android SDK build-tools 34.0.0 (aapt2/d8/zipalign/apksigner), platform android-34, and the Shizuku 13.1.5 AARs (api/aidl/provider/shared). Set `JAVA_HOME`, `ANDROID_SDK_ROOT`, and `SHIZUKU_DIR` if they are not in the default spots. To sign, pass `KEYSTORE`, `KEY_ALIAS`, and `KS_PASS_FILE` (a file whose first line is the password) through the environment; without `KEYSTORE` the script produces an unsigned APK. Never commit a keystore or password — `.gitignore` already excludes them, along with `build/` and APKs.

Note: this 1.7 source tree includes the binary assets (the native `fxrelay` daemon, wallpapers, launcher icons) recovered from the original v1.7 APK, so it can be rebuilt as-is.

### The fxrelay daemon

`fxrelay` is the native half of the app. The Java side only draws floating windows and sends it text commands over stdin; the daemon does the actual touch work:

- It opens the physical touchscreen under `/dev/input`, grabs it exclusively, and creates a virtual touchscreen through `/dev/uinput`.
- Real finger events are forwarded into the virtual device, and auto-click / swipe / recorded events are merged into the same stream — that is why your fingers and the auto clicks do not interrupt each other.
- Commands it understands include `SCREEN`, `AFF` (screen-to-touch affine transform), `TARGET`, `PSET`, `MODE`, `COUNT`, `START`, `STOP`, `TAP`, `FEED` (swipe), `REC START/STOP/SAVE/LOAD/CLEAR`, `PLAY`, `HOLD`, `YIELD` and `QUIT`. Run it with `--probe` for a self-check (uinput open/create, touch grab, device name and ranges) or `--verbose` for logging.
- Deployment: on start, the app extracts the binary matching your CPU from `assets/bin/` and, through Shizuku's shell, writes it to `/data/local/tmp/fxrelay3` (`chmod 700`) and execs it. Recordings live next to it as `/data/local/tmp/fxrec3_<window>.txt`.

**Rebuilding fxrelay:** honestly, you can't from this repo — the daemon's source was lost together with the original project (see Origin). The shipped binaries were extracted from the original APK and have not been modified since; they are not stripped, so symbols are still in there if you want to poke around. If you reimplement it, the command list above plus `--probe` output is the contract the Java side expects.

**Binary ↔ version correspondence:** the daemon binaries have not changed across releases. The same three files ship in v1.4, v1.5, v1.6 and the v1.7 release; only the Java side changed. (The old coexist2 build deployed the same daemon as `/data/local/tmp/fxrelay`; this build uses `fxrelay3` so both can be installed side by side — but never run both at once.)

| File | Arch | Size | SHA-256 |
|---|---|---|---|
| `fxrelay-arm` | ARM 32-bit (armeabi-v7a) | 59,132 B | `ad813c1bd404f7f30d10f4f662746c56b0a2e904717cd7812e3f05a3dabb98ee` |
| `fxrelay-arm64` | ARM 64-bit (arm64-v8a) | 53,960 B | `1f657e7d0709544b1e47ef490e8f04d4be5ca2d689f29d5a3f9e176cff4d9e56` |
| `fxrelay-x86_64` | x86-64 | 54,936 B | `34e727d1d83e2b80338d34f61726fe684bd68fb05912d6eeda494df25a346c12` |

### Architectures & tested devices

- Supported ABIs: `arm64-v8a`, `armeabi-v7a` and `x86_64`. At startup the app walks `Build.SUPPORTED_ABIS` and picks the first match (arm64 first, then x86_64, then 32-bit ARM). 32-bit x86 is not supported.
- Android: minSdk 26 (Android 8.0), targetSdk 34. Shizuku must be installed and running; no root needed.
- Actually tested on: **vivo S15e (V2190A), Android 13 / OriginOS, 1080×2404** — that is the owner's only phone, so that is the whole test lab. The owner has also tested this 1.7 build on their own phone. Other devices/ROMs are untested; if the self-check on the home screen shows `/dev/uinput` or touch-grab failures, your ROM is probably blocking it. Reports from other models are welcome in Issues (include the self-check output).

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

> ⚠ **仅用于合法用途。** 请遵守目标应用/游戏的规则——很多游戏会检测自动化行为，违规使用后果自负。
>
> **使用场景声明：** 本软件是重复点击/滑动的辅助工具，不是外挂。只应在你有权操作的设备和账号上、且规则允许的场景里使用；不得用于作弊、刷量或绕过平台限制。

### 1.7 发行说明

- 版本 **1.7**（versionCode 9），包名 `com.fx.relay.coexist3`，应用名 **DSH Clicker**，不带多余后缀。
- 本版用新签名证书 **DSH Clicker III**（SHA-256 指纹 `25:CF:50:5C:BC:66:CB:DB:0E:30:4F:0F:B6:F1:A6:0F:23:E1:83:C3:17:8F:7F:DC:BC:3D:FD:E4:C9:2F:64:48`）。旧签名钥匙已丢失，所以本版**不能覆盖升级旧的 coexist2 版**；包名是新的，可以和旧版同时安装。不要同时运行两个版本，先停旧版再开新版。桌面上可能出现两个同名图标。
- 配置迁移：在旧版悬浮窗管理里逐个分享窗口（录制会一起带上），再在本版导入；重名时选覆盖、改名或追加。
- 完整变更见 [CHANGELOG.md](CHANGELOG.md)。

### 功能

- 多窗口点击/按住/滑动触点，同时或顺序执行，次数/无限，倍速调节
- 录制回放连招（录制按钮要进设置打开开关才出现，因为某人老误触）
- 配置分享：在悬浮窗管理里分享某个窗口的配置，文件或纯文字导入，重名可选覆盖/重命名/追加，导入是追加的，不会冲掉你原有的窗口
- 录制内容现在随配置一起分享，对方导入后可以直接回放
- 磨砂风格（磨砂/边缘映射可调），内置 4 张壁纸 + 自添加不限张数，深浅色模式
- 中文 / 英文界面切换
- 安装包只有约 0.7MB，比一张照片还小
- 可以删除选中的触点，不只是最后一个；防重复启动，避免两个版本抢触摸屏
- 闪退日志保存到 Download 文件夹，下次打开会提醒，并有 GitHub/邮件反馈入口
- 首次打开有使用条款和后台保活引导，可以跳过
- 锁定穿透、隐藏轨迹、连按 3 次音量键紧急停止

### 截图

<!-- 待补截图 -->

### 安装

1. 先安装并激活 [Shizuku](https://shizuku.rikka.app/)。
2. 从 Releases 装 APK，给悬浮窗权限，进应用授权 Shizuku。从旧 coexist2 版过来时，本版是并排安装、不能覆盖升级；先停掉旧版，再把旧版每个窗口分享出来导入本版。
3. 首次打开先同意使用条款，再按后台保活引导允许「后台高耗电」（电池不限制），到最近任务里锁定后台，免得被系统杀后台。引导不想弄可跳过，主页按钮随时能开。

### 配置分享玩法

- 每个悬浮窗有自己同名的配置。在悬浮窗管理里点某个窗口的「分享」，配置文本同时复制到剪贴板。
- 导入可选文件或粘贴文本，名字一起导入，重名时可选覆盖、重命名或追加，导入的窗口是加进现有列表，不会替换掉原来的。
- 录制内容包含在分享的配置里：把录好的连招分享出去，对方导入就能直接回放。覆盖、改名、追加导入都保留录制；没有录制的窗口照常导入。如果有录制却读不到或写不进（比如 Shizuku 没授权），会直接报错，不会悄悄把录制丢掉。

### 构建

不用 Gradle，`build.sh` 一条流水线搞定：aapt2 → javac → d8 → zipalign → apksigner。需要 JDK 17、Android build-tools 34.0.0（aapt2/d8/zipalign/apksigner）、platform android-34 和 Shizuku 13.1.5 的几个 AAR（api/aidl/provider/shared）。工具不在默认位置时，用环境变量设置 `JAVA_HOME`、`ANDROID_SDK_ROOT`、`SHIZUKU_DIR`。签名时通过环境变量传 `KEYSTORE`、`KEY_ALIAS`、`KS_PASS_FILE`（密码文件第一行是密码）；不传 `KEYSTORE` 就只做未签名 APK。签名钥匙和密码别提交进仓库，`.gitignore` 已经排除了钥匙、密码、`build/` 和 APK。

注：这份 1.7 源码包含从原 1.7 APK 恢复的二进制文件（原生守护进程、壁纸、图标），可以直接重新构建。

### fxrelay 守护进程

`fxrelay` 是这个应用的原生部分。Java 侧只负责画悬浮窗、通过 stdin 给它发文本命令，真正的触摸活儿是它干的：

- 打开 `/dev/input` 下的物理触摸屏并独占，再通过 `/dev/uinput` 创建一个虚拟触摸屏。
- 真实手指的事件转发进虚拟设备，自动点击/滑动/录制回放的事件合并进同一条流——所以手指和连点互不打断。
- 它认识的命令包括 `SCREEN`、`AFF`（屏幕到触摸坐标的仿射变换）、`TARGET`、`PSET`、`MODE`、`COUNT`、`START`、`STOP`、`TAP`、`FEED`（滑动）、`REC START/STOP/SAVE/LOAD/CLEAR`、`PLAY`、`HOLD`、`YIELD`、`QUIT`。带 `--probe` 运行是自检（uinput 打开/创建、触摸独占、设备名和量程），带 `--verbose` 是详细日志。
- 部署方式：启动时应用按 CPU 从 `assets/bin/` 取对应二进制，经 Shizuku 的 shell 写到 `/data/local/tmp/fxrelay3`（`chmod 700`）再执行。录制文件在它旁边，叫 `/data/local/tmp/fxrec3_<窗口号>.txt`。

**重编 fxrelay：**说实话，从这个仓库编不出来——守护进程的源码和原项目一起丢了（见「来历」）。现在发的二进制是从原 APK 里提取的，之后没改过；没 strip，符号还在，想研究可以自己扒。如果你要重写一个，上面那串命令加 `--probe` 的输出就是 Java 侧认的接口。

**二进制与版本对应：**守护进程二进制在各版本间没变过。v1.4、v1.5、v1.6 和 v1.7 发行版装的都是同一套三个文件，变的只有 Java 侧。（旧版把同一守护进程部署为 `/data/local/tmp/fxrelay`，本版叫 `fxrelay3`，所以能同时安装——但别同时运行。）

| 文件 | 架构 | 大小 | SHA-256 |
|---|---|---|---|
| `fxrelay-arm` | ARM 32 位（armeabi-v7a） | 59,132 B | `ad813c1bd404f7f30d10f4f662746c56b0a2e904717cd7812e3f05a3dabb98ee` |
| `fxrelay-arm64` | ARM 64 位（arm64-v8a） | 53,960 B | `1f657e7d0709544b1e47ef490e8f04d4be5ca2d689f29d5a3f9e176cff4d9e56` |
| `fxrelay-x86_64` | x86-64 | 54,936 B | `34e727d1d83e2b80338d34f61726fe684bd68fb05912d6eeda494df25a346c12` |

### 架构与测试机型

- 支持的 ABI：`arm64-v8a`、`armeabi-v7a`、`x86_64`。启动时按 `Build.SUPPORTED_ABIS` 顺序挑第一个匹配的（先 arm64，再 x86_64，最后 32 位 ARM）。32 位 x86 不支持。
- 安卓版本：minSdk 26（Android 8.0），targetSdk 34。需要装好并运行 Shizuku，不需要 root。
- 实际测过的机型：**vivo S15e（V2190A），Android 13 / OriginOS，1080×2404**——作者就这一台手机，测试实验室就这么大。作者也已在自己手机上测试过这个 1.7 版。其他机型/ROM 没测过；如果主页自检显示 `/dev/uinput` 或独占触摸失败，多半是你的 ROM 拦了。欢迎在 Issues 里报其他机型的结果（带上自检输出）。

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
