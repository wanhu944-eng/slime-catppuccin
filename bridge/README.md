# Slime • Catppuccin 独立版 1.6.4

此源码支持 Minecraft 1.21.1、1.21.4 和 1.21.11 Fabric，按游戏版本分别构建。需要 Java 21 或更高版本、Fabric Loader 0.19.2 或更高版本、Fabric API 和对应游戏版本的 SlimefunHelper。Meteor Client 与 Catppuccin Screenshot 均为可选，未安装时也能使用全部独立界面动效。

## 安装

1. 退出游戏，移出原来的 slime-catppuccin 界面插件，保留 SlimefunHelper 本体和配置。新旧插件使用相同的模组 ID，只能放一份。
2. 按游戏版本选择文件名中带有 `+mc1.21.1`、`+mc1.21.4` 或 `+mc1.21.11` 的 JAR，将对应的单个文件放入该实例的 `mods` 目录。
3. 启动后用原 Slime 界面快捷键打开面板。已有 Meteor 和主题插件可以保留。

支持 SlimefunHelper `>= 1.1.7.2`（不设版本上限），已在 1.2.2.4 与 1.2.3.1 上验证。中文环境下使用内置标签，已安装的本地同名翻译优先。后续新版本不会再被 Fabric 的版本上限拦截，但若 SlimefunHelper 发生破坏性 API 改动，仍可能需要更新模组。

建议 1.21.1 和 1.21.4 配合对应版本的 SlimefunHelper 1.2.3.1。使用 Fabric API 0.116.17+1.21.1 或 0.119.4+1.21.4 时，SlimefunHelper 1.2.2.1 与 1.2.2.2 在仅安装本体及 Fabric API 的对照实例中也会因 Indigo 注入失败而无法启动。遇到这种组合请升级 SlimefunHelper。此项目保留 1.6.4 的依赖下限和无上限策略。

## 进服署名

进入单人世界或加入服务器时，客户端会在自己的聊天框中显示一次 `[Slime] Catppuccin UI 已加载 · 出品人 L___0`。前缀使用主题色，名字使用金色。重生和维度切换不会重复提示，断开后重新进入会再次显示。插件只调用本地聊天栏，不会发消息到公屏。

## 界面说明

按 1.5.0 的主题调整半透明窗口、标题栏、分类图标、文字、顶栏、底部提示、启用标记和组间距。游戏内不再对整个画面做模糊或压暗处理。面板底色的不透明度为 62%，背后有一层 40% 的阴影。默认使用紫色，可在“界面”切换颜色。界面内置 Noto Sans SC 字体（SIL OFL 1.1，见 `resources/assets/slime_catppuccin_bridge/fonts/OFL.txt`），不再依赖本机安装的中文字体；这修复了 PojavLauncher / Fold Craft Launcher 等缺少 AWT 系统字体时文字显示为方框的问题。

## 操作与迁移

- 左键切换，右键打开设置，中键收藏。Ctrl + F 搜索，Esc 返回。点击标题栏折叠或展开，按住拖动可移动面板。长列表可滚轮滚动，设置页标题左侧的书签可切换收藏。
- 在“界面”调整配色、面板染色、点击与滑过拨轮音量。可用预设色、RGB 滑条或输入三位和六位十六进制颜色，按 Enter 或“应用”确认。正中显示的游戏标志仍由游戏绘制，夜湖启动背景跟随主题色。
- 可在设置页修改常用开关、颜色、追踪选项、键位、网格位置、数值和文本。颜色和文本采用独立输入框，部分枚举用左右点击区域切换。复杂列表、自定义映射等特殊参数请用“高级编辑”打开 Slime 自己的编辑器。
- 继承 `config/slime-screenshot-ui.properties` 的显式主题色、收藏、音量和已有面板位置。未指定颜色时使用默认紫色，独立版不会自动跟随 Meteor 的全局主题。新位置单独保存，重置布局保留主题与音量。
- 动效包括 200 毫秒的行悬停渐变、300 毫秒的开关缓动、顶栏过渡和面板折叠动画。鼠标移出行时立即结束悬停高亮以免拖尾。拨轮音只由鼠标进入新行触发，最短间隔 28 毫秒。

## 构建

使用支持 Java 21 的 JDK 和 Python 3.10 或更高版本。在解压的 bridge 目录运行下列命令，将路径替换为本机路径。使用启动过的 Fabric 实例，其版本目录包含同名游戏 JAR、版本 JSON 和 `.fabric/remappedJars`，并从 `.minecraft/libraries` 读取库文件。编译参考依赖为 SlimefunHelper 1.2.2.4。

**按目标版本选择一条命令执行。**

```powershell
python build.py "D:\MC\versions\1.21.1-Fabric" "D:\deps\SlimefunHelper-1.21.1-1.2.2.4.jar" 1.21.1
python build.py "D:\MC\versions\1.21.4-Fabric" "D:\deps\SlimefunHelper-1.21.4-1.2.2.4.jar" 1.21.4
python build.py "D:\MC\versions\1.21.11-Fabric" "D:\deps\SlimefunHelper-1.21.11-1.2.2.4.jar" 1.21.11
```

产物写到同级 build 目录。构建不联网，不修改实例。`src` 保留共用的模块浏览器、动效、设置和字体加载逻辑。`shared` 包含 Slime 接口、音效及夜湖场景。`adapters/legacy` 适配 1.21.1 和 1.21.4 的输入、纹理及启动画面，两个版本各自的子目录负责处理像素通道和绘图接口。`adapters/1.21.11` 保留新版事件和渲染接口。构建脚本只编译目标版本所需的代码，并为产物写入确切的 Minecraft 依赖。资源内含 19 个音效文件和内置的 Noto Sans SC 字体，无需运行可选的音效生成脚本。

许可证为 GPL-3.0-only，详见 resources/LICENSE 与 resources/NOTICE.md。
