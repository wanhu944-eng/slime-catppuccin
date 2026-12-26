# Slime • Catppuccin 独立版 1.6.4

适用于 **Minecraft 1.21.1 / 1.21.4 / 1.21.11 Fabric** 的 SlimefunHelper 独立界面插件。无需安装 Meteor Client 或 Catppuccin Screenshot；JAR 内置 Noto Sans SC 字体（SIL OFL 1.1），在缺少系统字体的手机启动器中也能正常显示中文与英文。

## 下载

按游戏版本**只安装对应一个 JAR**：

| Minecraft | 放入 `mods` 的界面插件 | 测试用 Fabric API |
| --- | --- | --- |
| 1.21.11 | `slime-catppuccin-standalone-1.6.4+mc1.21.11.jar` | 0.141.7+1.21.11 |
| 1.21.4 | `slime-catppuccin-standalone-1.6.4+mc1.21.4.jar` | 0.119.4+1.21.4 |
| 1.21.1 | `slime-catppuccin-standalone-1.6.4+mc1.21.1.jar` | 0.116.17+1.21.1 |

- 共用源码包（支持三个目标）：`slime-catppuccin-standalone-1.6.4-multi-source.zip`，解压后为 `bridge/`。
- 1.21.11 首发时的单目标源码包：`slime-catppuccin-standalone-1.6.4+mc1.21.11-source.zip`。
- 校验值：`SHA256SUMS.txt`。
- 1.21.1 / 1.21.4 适配详情：[安装与兼容性.md](安装与兼容性.md)；1.21.11 说明：[安装与验证.md](安装与验证.md)。

## 功能特性

- **独立渲染器**：不依赖 Meteor 的控件和主题系统；Fabric API + SlimefunHelper 即可运行。Meteor Client 与 Catppuccin Screenshot 均为可选。
- **界面动效**：200 毫秒的行悬停渐变、300 毫秒的开关缓动、顶栏过渡、面板折叠动画；鼠标移出行时立即结束悬停高亮以免拖尾。
- **主题界面**：半透明窗口、标题栏、分类图标、文字、顶栏、底部提示、启用标记和组间距；游戏内不再对整个画面做模糊或压暗处理。面板底色不透明度 62%，背后一层 40% 阴影。
- **可移动面板**：点击标题栏折叠或展开，按住拖动可移动面板；长列表可滚动；设置页标题左侧的书签可切换收藏。
- **独立设置页**：可修改常用开关、颜色、追踪选项、键位、网格位置、数值与文本；颜色和文本有独立输入框，复杂参数可进入 Slime 原生“高级编辑”界面。
- **界面页**：预设色、RGB 滑条或三位/六位十六进制颜色，按 Enter 或“应用”确认；可调面板染色、点击音量、滑过拨轮音量和四种内置音色。
- **进服署名**：进入单人世界或服务器时，在本地聊天栏显示一次 `[Slime] Catppuccin UI 已加载 · 出品人 L___0`。不会发送到公聊；重生或维度切换不会重复提示，退出重进后会再次显示。
- **中文标签**：内置中文标签，已安装的本地同名翻译优先。
- **内置字体**：随 JAR 携带 Noto Sans SC，不依赖系统 AWT 字体；系统字体只作为极端情况下的回退。

## 环境要求

- Minecraft **1.21.1 / 1.21.4 / 1.21.11**、**Fabric**
- Java 21 或更高版本、Fabric Loader 0.19.2 或更高版本
- Fabric API（使用与游戏版本匹配的版本）
- 对应 Minecraft 版本的 **SlimefunHelper**：`>= 1.1.7.2`（不设版本上限；1.2.2.4 与 1.2.3.1 已实测）
  - 1.21.1 / 1.21.4 推荐使用 SlimefunHelper 1.2.3.1，并搭配上表所列 Fabric API 进行测试。
  - 1.21.1 / 1.21.4 使用上述 Fabric API 时，SlimefunHelper 1.2.2.1 与 1.2.2.2 会出现上游 Indigo 注入错误，即使移除界面插件也会发生；请升级 SlimefunHelper 到 1.2.3.1。
- Meteor Client、Catppuccin Screenshot：不需要（可保留）

## 安装

1. 退出游戏，移出原来的 `slime-catppuccin` 界面插件（新旧插件使用相同的模组 ID，只能放一份）；保留 SlimefunHelper 本体与已有配置。
2. 按上表选择**与 Minecraft 版本对应的一个 JAR**，放入该实例的 `mods` 文件夹。
3. 启动游戏，进入世界后用 Slime 原来的界面快捷键打开面板。已有 Meteor Client 和主题插件可以保留，也可以不安装。
4. 已有主题色、面板位置、收藏和音量保存在 `config/slime-screenshot-ui.properties`；用“界面 → 重置面板位置和展开状态”可以恢复默认布局，保留配色和音量。

## 界面操作

| 操作 | 效果 |
| --- | --- |
| 悬停、左键、右键、中键 | 拨轮提示及说明、切换模块、打开设置、收藏 |
| Ctrl + F | 按中文名称、英文名称或设置搜索模块 |
| 点击或拖动分类标题 | 折叠、展开、移动面板，重新打开时保留位置 |
| 快捷键 | 在模块设置中绑定按键，在快捷键页输入键名反查模块 |
| 界面 → 主题与界面 | 十种预设、RGB 滑杆、十六进制色号和面板同色开关 |
| 界面 → 提示音 | 分别调整总音量和拨轮音量，切换和试听四种内置音色 |

支持自定义音效的 SlimefunHelper 版本可以在提示音页打开音效目录，放入 OGG 文件后重载。未提供对应接口的早期版本使用内置音效。

## 实测结果

在 Windows、Java 25、Fabric Loader 0.20.1 上使用隔离实例测试，未安装 Meteor。1.21.1 与 1.21.4 均按 Java 21 编译。

| SlimefunHelper | 1.21.1 | 1.21.4 | 检查范围 |
| --- | --- | --- | --- |
| 1.2.3.1 | 通过 | 通过 | 单人世界，200 个模块、1,937 个设置项，内置中文字体、署名、动效、键位及音效 |
| 1.2.2.4 | 通过 | 通过 | 单人世界，199 个模块、1,903 个设置项，已有翻译、面板位置、收藏、主题和音量 |
| 1.2.2.3、1.2.2.5、1.2.2.6 | 通过 | 通过 | 客户端菜单中的界面交互及自定义音效 |
| 1.2.1.1、1.2.1.2、1.2.1.3、1.1.7.2 | 通过 | 通过 | 客户端菜单中的界面交互和内置音效 |
| 1.2.2.1、1.2.2.2 | 启动失败 | 启动失败 | 本体在上表 Fabric API 组合下发生 Indigo 注入错误 |

1.21.11 的完整字体修复与 1.2.3.1 兼容性测试记录见 [安装与验证.md](安装与验证.md) 与 [安装与兼容性.md](安装与兼容性.md)。

## 截图

| 版本 | 模块 | 设置 | 启动画面 | 署名 | 配色 | 音效 |
| --- | --- | --- | --- | --- | --- | --- |
| 1.21.1 | [模块](screenshots/1.21.1/modules.png) | [设置](screenshots/1.21.1/settings.png) | [启动](screenshots/1.21.1/startup.png) | [署名](screenshots/1.21.1/credit.png) | [配色](screenshots/1.21.1/theme.png) | [音效](screenshots/1.21.1/audio.png) |
| 1.21.4 | [模块](screenshots/1.21.4/modules.png) | [设置](screenshots/1.21.4/settings.png) | [启动](screenshots/1.21.4/startup.png) | [署名](screenshots/1.21.4/credit.png) | [配色](screenshots/1.21.4/theme.png) | [音效](screenshots/1.21.4/audio.png) |

1.21.11 的署名实测截图：[进游戏署名实测.png](进游戏署名实测.png)。

## 源码与构建

- `bridge/` 是 Minecraft 1.21.1、1.21.4、1.21.11 共用源码，包含构建脚本、资源、字体许可与源码说明。
- 构建需要支持 Java 21 的 JDK、Python 3.10+，以及一个启动过的对应版本 Fabric 实例和 SlimefunHelper 1.2.2.4 的 JAR（编译参考依赖）。在 `bridge` 目录按目标版本执行（路径替换为本机路径）：

```powershell
python build.py "D:\MC\versions\1.21.1-Fabric" "D:\deps\SlimefunHelper-1.21.1-1.2.2.4.jar" 1.21.1
python build.py "D:\MC\versions\1.21.4-Fabric" "D:\deps\SlimefunHelper-1.21.4-1.2.2.4.jar" 1.21.4
python build.py "D:\MC\versions\1.21.11-Fabric" "D:\deps\SlimefunHelper-1.21.11-1.2.2.4.jar" 1.21.11
```

构建不联网、不修改实例。`src` 为共用浏览器/动效/设置/字体逻辑，`shared` 为 Slime 接口、音效与夜湖，`adapters` 为各版本的输入、纹理和启动画面适配。详见 [bridge/README.md](bridge/README.md)。

1.21.1 与 1.21.4 的 JAR 已由共用源码包重新构建并核对 SHA-256 一致；1.21.11 的 JAR 沿用 1.6.4 首发构建。

## 许可证与致谢

本项目使用 **GPL-3.0-only**，完整文本见 [LICENSE](LICENSE) 与 [bridge/resources/LICENSE](bridge/resources/LICENSE)。

- 界面布局、主题、图标与交互参考 Pindour 的 Catppuccin Addon 2.1.0（GPLv3）以及本地 Slime Catppuccin 1.5.0 bridge；详见 [bridge/resources/NOTICE.md](bridge/resources/NOTICE.md)。
- 图标来自本地 Catppuccin Screenshot 2.1.0-screenshot.5.1 移植，原始图标集合署名见 `bridge/resources/NOTICE.md`。
- 内置 Noto Sans SC 字体使用 **SIL Open Font License 1.1**，见 [bridge/resources/assets/slime_catppuccin_bridge/fonts/OFL.txt](bridge/resources/assets/slime_catppuccin_bridge/fonts/OFL.txt)。
- 本仓库不包含 Minecraft、SlimefunHelper、Meteor 或主题插件的原始 JAR，也不包含用户配置、语言文件或游戏标志。

旧的 1.5.0 / 1.6.2 Files 与 Release 已移除；**1.6.3 与 1.6.4 的 Release 均保留**。1.6.4 的 Release 现同时提供 Minecraft 1.21.1、1.21.4、1.21.11 的独立版 JAR。
