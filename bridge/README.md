# Slime • Catppuccin 1.5.0

适用于 Fabric 的独立 SlimefunHelper 界面插件。一个实例只放对应 Minecraft 版本的一份 `slime-catppuccin` JAR。升级时先移出旧版界面插件。保留 SlimefunHelper 本体、Fabric API 和原配置文件。

| Minecraft | 支持的 SlimefunHelper | 界面依赖 |
| --- | --- | --- |
| 1.21.11 | 1.1.7.2、1.2.1.1 至 1.2.1.3、1.2.2.1 至 1.2.2.6 | Meteor Client 1.21.11-86 系列及 Catppuccin Screenshot 2.1.0-screenshot.5.1+mc1.21.11 |
| 1.21.4 | 1.1.7.2、1.2.1.1 至 1.2.1.3、1.2.2.3 至 1.2.2.6 | 内置渲染器 |
| 1.21.1 | 同 1.21.4 | 内置渲染器 |

要求 Java 21 或更高版本及 Fabric Loader 0.19.2 或更高版本。SlimefunHelper 本体须对应当前 Minecraft 版本。1.21.11 请选中 Catppuccin Screenshot 主题，其他 Meteor 主题会继续打开 Slime 原界面。

在 1.21.1 和 1.21.4，Slime 1.2.2.1 和 1.2.2.2 缺少 Indigo 的部分映射。只加载 Fabric API 与对应 Slime 本体也会在初始化时出现相同错误。这两个游戏版本的构建在 Fabric 解析依赖时就会排除这四种组合。推荐同一游戏版本的 Slime 1.2.2.4 或 1.2.2.6。

## 使用

- 用 Slime 自己的界面快捷键打开面板。左键切换功能，右键进入设置，Ctrl + F 搜索，Esc 返回。1.21.11 在模块设置中点星标收藏。1.21.1 和 1.21.4 也可中键收藏。
- 在“界面”页改配色或操作音效。主题、收藏与音量沿用 `config/slime-screenshot-ui.properties`。1.21.11 继续保存面板位置，两个旧版游戏采用固定分栏并保存折叠状态。
- 初次加载时，夜湖背景跟随主题色。游戏继续绘制原有文字与标志，并负责进度和完成回调。重载资源包仍使用游戏本身的界面。
- 鼠标进入新的功能行时触发一次拨轮声，最短间隔 28 毫秒。默认相对音量为 78%，已有设置优先。19 段内置音频对应 17 个声音事件。Slime 1.2.2.2 起提供本地音频接口，界面还可选取 `slimefunhelper/assets/slimefunhelper/sounds/ui` 中已由游戏加载的小写 OGG 文件。早期 Slime 使用内置音效。
- 界面读取 Slime 模块的真实设置与显示条件。对应语言的本地翻译文件（如 `slimefunhelper/assets/slimefunhelper/lang/zh_cn.json`）可补充中文显示。没有该文件时使用游戏和 Slime 本身提供的文本。
- 1.21.1 和 1.21.4 可直接编辑布尔值、按键和普通枚举。复杂参数点“高级编辑”交给 Slime 原生编辑器。字体使用系统中可用的中文字体，部分控件和位置与 Meteor 版有差别。

## 源码与构建

- `shared` 负责 Slime 插件入口、旧版界面入口、设置与翻译适配、音频、通用夜湖动画。Slime 1.1.7.2 只通过旧入口打开。1.2.x 支持插件生命周期。通过运行时检测读取旧版嵌套及新版独立的 WrapperConfigRef，分组信息不可用时按原顺序显示。
- `src` 提供 Minecraft 1.21.11 的 Meteor 界面。`portable` 提供两个旧版游戏的独立界面。`adapters` 分别处理 Minecraft 1.21.1 和 1.21.4 的纹理写入和绘制。
- Windows 构建需要支持 Java 21 的 JDK 与 Python 3.10 或更高版本。示例使用已启动过的 Fabric 独立实例，包含版本 JSON、游戏 JAR、`.fabric/remappedJars` 以及共用的 `libraries` 文件夹。编译参考版本固定采用该游戏版本的 Slime 1.2.2.4。它无需放入实际游玩的 mods 文件夹。1.21.11 的 Meteor 和主题 JAR 从对应实例读取。
- 在解压后的 `bridge` 目录执行所需命令，替换实例和依赖的本地路径。

```powershell
python build.py "D:\MC\versions\1.21.11-Fabric" "D:\deps\SlimefunHelper-1.21.11-1.2.2.4.jar" 1.21.11
python build.py "D:\MC\versions\1.21.4-Fabric" "D:\deps\SlimefunHelper-1.21.4-1.2.2.4.jar" 1.21.4
python build.py "D:\MC\versions\1.21.1-Fabric" "D:\deps\SlimefunHelper-1.21.1-1.2.2.4.jar" 1.21.1
```

输出位于与 `bridge` 同级的 `build` 文件夹。构建过程只读取实例文件，不会自动下载安装依赖。声音已经包含在资源目录中。可选的 `make_sounds.py` 和 `make_wheel.py` 使用 NumPy 与 FFmpeg 重新合成音效。

插件使用 GPL-3.0-only。来源和许可见 `resources/NOTICE.md`、`resources/LICENSE`。发布包不包含 Minecraft、SlimefunHelper、Meteor 或主题插件的原始 JAR，不包含用户配置、语言文件或游戏标志。
