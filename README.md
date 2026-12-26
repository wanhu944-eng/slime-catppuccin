# Slime • Catppuccin 独立版 1.6.4

适用于 **Minecraft 1.21.11 Fabric** 的 SlimefunHelper 独立界面插件；带独立配色、动态界面、夜湖启动背景、操作音效与进服署名。

**不再依赖 Meteor Client 或 Catppuccin Screenshot**：两者不安装也能使用全部独立界面动效，已有安装可以保留。

![进游戏署名与界面实测](进游戏署名实测.png)

## 1.6.4 更新

- **内置字体**：JAR 内置 Noto Sans SC 字体（SIL OFL 1.1），不再依赖本机安装的中文字体。
- 修复在 **PojavLauncher / Fold Craft Launcher 等手机启动器**（Java AWT 没有系统字体）中文字全部显示成方框的问题；桌面端也统一使用内置字体。

## 功能特性

- **独立渲染器**：不依赖 Meteor 的控件和主题系统；Fabric API + SlimefunHelper 即可运行。
- **界面动效**：200 毫秒的行悬停渐变、300 毫秒的开关缓动、顶栏过渡、面板折叠动画；鼠标移出行时立即结束悬停高亮以免拖尾。
- **主题界面**：按 1.5.0 的主题调整半透明窗口、标题栏、分类图标、文字、顶栏、底部提示、启用标记和组间距。游戏内不再对整个画面做模糊或压暗处理；面板底色不透明度 62%，背后一层 40% 阴影。
- **可移动面板**：点击标题栏折叠或展开，按住拖动可移动面板；长列表可滚动；设置页标题左侧的书签可切换收藏。
- **独立设置页**：可修改常用开关、颜色、追踪选项、键位、网格位置、数值与文本；颜色和文本有独立输入框，复杂参数可进入 Slime 原生“高级编辑”界面。
- **界面页**：预设色、RGB 滑条或三位/六位十六进制颜色，按 Enter 或“应用”确认；可调面板染色、点击音量和滑过拨轮音量。
- **进服署名**：进入单人世界或服务器时，在本地聊天栏显示一次 `[Slime] Catppuccin UI 已加载 · 出品人 L___0`。不会发送到公聊；重生或维度切换不会重复提示，退出重进后会再次显示。
- **中文标签**：内置中文标签，已安装的本地同名翻译优先。
- **内置字体**：随 JAR 内置 Noto Sans SC 字体，不依赖系统 AWT 字体；系统字体只作为极端情况下的回退。

## 下载

| 文件 | 说明 |
| --- | --- |
| `slime-catppuccin-standalone-1.6.4+mc1.21.11.jar` | 插件本体。**只安装这一个 JAR** |
| `slime-catppuccin-standalone-1.6.4+mc1.21.11-source.zip` | 对应的完整源码包 |
| `SHA256SUMS.txt` | 下列发布文件的 SHA-256 |
| `安装与验证.md` | 安装、操作、迁移与测试记录 |
| `进游戏署名实测.png` | 单人存档进服署名实测截图 |

`bridge/` 是从源码包解压出的源码目录，包含构建脚本、资源与源码 README。

## 环境要求

- Minecraft **1.21.11**、**Fabric**
- Java 21 或更高版本
- Fabric Loader 0.19.2 或更高版本
- Fabric API
- 对应 Minecraft 版本的 **SlimefunHelper**：`>= 1.1.7.2`（不再设置版本上限；已在 1.2.2.4 与 1.2.3.1 上验证）
- Meteor Client、Catppuccin Screenshot：**不需要**（可选保留）

## 安装

1. 退出游戏，移出原来的 `slime-catppuccin` 界面插件（包括 1.5.0 旧版）。新旧插件使用相同的模组 ID，只能放一份；保留 SlimefunHelper 本体与已有配置。
2. 将 `slime-catppuccin-standalone-1.6.4+mc1.21.11.jar` 放入该实例的 `mods` 文件夹。
3. 启动游戏，用 Slime 原来的界面快捷键打开面板。已有 Meteor Client 和主题插件可以保留。

## 操作

- 左键切换，右键打开设置，中键收藏；`Ctrl + F` 搜索，`Esc` 返回。
- 点击标题栏折叠或展开，按住拖动可移动面板；长列表可用滚轮滚动。
- 设置页标题左侧的书签可切换收藏；复杂参数使用“高级编辑”打开 Slime 自己的编辑器。
- 已有配置会继承 `config/slime-screenshot-ui.properties` 中显式的主题色、收藏、音量和旧面板位置；新位置单独保存，重置布局保留主题与音量。
- 未指定主题色时使用默认紫色；独立版不会自动跟随 Meteor 的全局主题。

更详细的安装、迁移、界面说明和验证记录见 [安装与验证.md](安装与验证.md)；源码构建与结构见 [bridge/README.md](bridge/README.md)。

## 源码与构建

需要支持 Java 21 的 JDK 和 Python 3.10+，以及一个启动过的 Minecraft 1.21.11 Fabric 实例（含同名游戏 JAR、版本 JSON 与 `.fabric/remappedJars`）和 SlimefunHelper 1.2.2.4 的 JAR。构建过程不联网、不修改实例。

在 `bridge` 目录运行（把路径替换成本机路径）：

```powershell
python build.py "D:\MC\versions\1.21.11-Fabric" "D:\deps\SlimefunHelper-1.21.11-1.2.2.4.jar" 1.21.11
```

产物写入 `bridge` 同级的 `build` 目录。用本目录源码包重新编译得到的 JAR 与发布 JAR 的 SHA-256 一致（见 `SHA256SUMS.txt`）。

## 验证

- 在 Minecraft 1.21.11 + SlimefunHelper 1.2.2.4 的隔离单人存档中测试：首次进入显示一次署名提示；切换下界、死亡重生未重复提示；退出重进后会再次显示。
- 1.6.3 在 Minecraft 1.21.11 + SlimefunHelper 1.2.3.1 的隔离客户端（无 Meteor）中验证：模块页正常显示，`Ctrl + F` 搜索、界面配色页和模块设置页均可打开，日志无异常。
- 1.6.4 在相同的隔离客户端中验证内置字体正常渲染，模块页、搜索、界面配色页和模块设置页均正常显示。
- 署名只调用本地聊天栏，没有向公屏发送消息，未连接公共服务器。
- 用源码包重建的 JAR 与发布 JAR 的 SHA-256 一致。
- 发布文件与截图的 SHA-256 记录在 `SHA256SUMS.txt`。

## 许可证与致谢

本项目使用 **GPL-3.0-only**，完整文本见 [LICENSE](LICENSE) 与 [bridge/resources/LICENSE](bridge/resources/LICENSE)。

- 界面布局、主题、图标与交互参考 Pindour 的 Catppuccin Addon 2.1.0（GPLv3）以及本地 Slime Catppuccin 1.5.0 bridge；详见 [bridge/resources/NOTICE.md](bridge/resources/NOTICE.md)。
- 图标来自本地 Catppuccin Screenshot 2.1.0-screenshot.5.1 移植，原始图标集合署名见 `bridge/resources/NOTICE.md`。
- 内置的 Noto Sans SC 字体使用 **SIL Open Font License 1.1**，许可文本见 [bridge/resources/assets/slime_catppuccin_bridge/fonts/OFL.txt](bridge/resources/assets/slime_catppuccin_bridge/fonts/OFL.txt)。
- 本仓库不包含 Minecraft、SlimefunHelper、Meteor 或主题插件的原始 JAR，也不包含用户配置、语言文件或游戏标志。

从 1.6.2 起，本仓库只维护 1.21.11 独立版；1.6.3 起 SlimefunHelper 依赖不设版本上限。旧的 1.5.0 / 1.6.2 Files 与 Release 已移除；**1.6.3 的 Release 页面及附件保留**供回退下载（主分支文件仍为 1.6.4）。

> 1.6.3 兼容性说明：依赖声明改为 `slimefunhelper >=1.1.7.2`，所以 Fabric 不会再用 `<=1.2.2.6` 拦截更新版本的 SlimefunHelper；1.2.3.1 已实测通过。后续版本只要保留现有插件接口就能直接尝试加载，反射适配会在部分接口变化时回退；如果 SlimefunHelper 发生破坏性 API 改动，仍可能需要更新模组。
