# Slime • Catppuccin

适用于 Fabric 的 SlimefunHelper 独立界面插件：为 Slime 模块浏览器换上 Catppuccin 风格外观，并加入主题色、收藏、夜湖启动背景、操作音效与拨轮声。

当前版本：**1.5.0**

![Slime • Catppuccin 界面预览（Minecraft 1.21.11）](界面预览-1.21.11.png)

## 功能

- 用 Slime 自己的快捷键打开面板：左键切换功能，右键进入设置，`Ctrl + F` 搜索，`Esc` 返回。
- 主题色、收藏、夜湖启动背景、操作音效与拨轮声保留，配色和音量沿用 `config/slime-screenshot-ui.properties`。
- `1.21.11` 使用 Meteor 控件与可移动面板；`1.21.1` 和 `1.21.4` 使用独立的固定分栏，支持折叠、滚动与中键收藏。
- 布尔值、普通枚举和按键可直接修改，复杂参数通过“高级编辑”交给 Slime 原生编辑器。
- 读取 Slime 模块的真实设置与显示条件，中文标签优先使用已有语言文件。
- 19 段内置音频对应 17 个声音事件；鼠标进入新功能行时触发一次拨轮声，最短间隔 28 毫秒。

## 兼容性

| Minecraft | 支持的 SlimefunHelper | 界面依赖 |
| --- | --- | --- |
| 1.21.11 | 1.1.7.2、1.2.1.1 至 1.2.1.3、1.2.2.1 至 1.2.2.6 | Meteor Client 1.21.11-86 系列、Catppuccin Screenshot 2.1.0-screenshot.5.1+mc1.21.11 |
| 1.21.4 | 1.1.7.2、1.2.1.1 至 1.2.1.3、1.2.2.3 至 1.2.2.6 | 内置渲染器 |
| 1.21.1 | 同 1.21.4 | 内置渲染器 |

要求 Java 21 或更高版本、Fabric Loader 0.19.2 或更高版本；SlimefunHelper 本体须对应当前 Minecraft 版本。

`1.21.1` 和 `1.21.4` 不兼容 SlimefunHelper 1.2.2.1、1.2.2.2（缺少 Indigo 映射，Fabric 会在依赖解析阶段排除这两种组合）；推荐使用对应游戏版本的 SlimefunHelper 1.2.2.4 或 1.2.2.6。

更完整的实测记录见 [安装与兼容性实测.md](安装与兼容性实测.md)。

## 快速开始

1. 只安装对应游戏版本的一个 JAR：
   - `slime-catppuccin-1.5.0+mc1.21.11.jar`
   - `slime-catppuccin-1.5.0+mc1.21.4.jar`
   - `slime-catppuccin-1.5.0+mc1.21.1.jar`
2. 退出游戏后移出旧版界面插件，保留 SlimefunHelper 本体、Fabric API 和已有配置。
3. 确认安装了对应版本的 SlimefunHelper 及上表所列依赖。
4. 启动游戏，用 Slime 的快捷键打开面板。`1.21.11` 需选中 Catppuccin Screenshot 主题，其他 Meteor 主题仍会打开 Slime 原界面。

## 界面预览

| Minecraft 1.21.11 | Minecraft 1.21.4 | Minecraft 1.21.1 |
| --- | --- | --- |
| ![1.21.11](界面预览-1.21.11.png) | ![1.21.4](界面预览-1.21.4.png) | ![1.21.1](界面预览-1.21.1.png) |

## 仓库结构

```text
.
├── bridge/                        源码（自源码包解压，构建入口与源码 README 在此）
│   ├── README.md                  详细的源码结构、使用与构建说明
│   ├── build.py                   构建脚本
│   ├── src/                       Minecraft 1.21.11 Meteor 界面
│   ├── portable/                  Minecraft 1.21.1 / 1.21.4 独立界面
│   ├── adapters/                  两个旧版游戏的纹理与绘制适配
│   ├── shared/                    Slime 插件入口、旧版入口、设置/翻译/音频/夜湖
│   └── resources/                 插件资源、GPL-3.0 许可证与 NOTICE
├── 安装与兼容性实测.md             安装步骤、兼容性矩阵与测试范围
├── 界面预览-*.png                  三个版本的界面截图
├── slime-catppuccin-1.5.0+mc*.jar 构建好的发布文件
├── Slime-Catppuccin-1.5.0-source.zip  对应源码压缩包
├── SHA256SUMS.txt                 发布文件与截图的 SHA-256
├── LICENSE                        GPL-3.0-only
└── .gitignore
```

## 从源码构建

需要支持 Java 21 的 JDK、Python 3.10+、已启动过的 Fabric 独立实例（包含版本 JSON、游戏 JAR、`.fabric/remappedJars` 以及共用的 `libraries` 文件夹）。构建过程只读取实例文件，不会自动下载依赖。

在 `bridge/` 目录中执行（将路径替换为你机器上的实际路径）：

```powershell
python build.py "D:\MC\versions\1.21.11-Fabric" "D:\deps\SlimefunHelper-1.21.11-1.2.2.4.jar" 1.21.11
python build.py "D:\MC\versions\1.21.4-Fabric"  "D:\deps\SlimefunHelper-1.21.4-1.2.2.4.jar"  1.21.4
python build.py "D:\MC\versions\1.21.1-Fabric"  "D:\deps\SlimefunHelper-1.21.1-1.2.2.4.jar"  1.21.1
```

输出位于 `bridge` 同级的 `build` 文件夹（该目录已加入 `.gitignore`）。编译参考版本固定采用对应游戏版本的 SlimefunHelper 1.2.2.4；`1.21.11` 的 Meteor 与 Catppuccin 主题 JAR 从对应实例读取。可选的 `make_sounds.py` 与 `make_wheel.py` 使用 NumPy 与 FFmpeg 重新合成音效。

源码包内 `bridge/README.md` 提供了更详细的结构、接口与实现说明。

## 发布文件与校验

根目录中的 JAR、源码压缩包、安装说明与截图都列在 `SHA256SUMS.txt` 中。在仓库根目录验证：

```powershell
Get-FileHash -Algorithm SHA256 slime-catppuccin-1.5.0+mc1.21.1.jar, slime-catppuccin-1.5.0+mc1.21.4.jar, slime-catppuccin-1.5.0+mc1.21.11.jar, Slime-Catppuccin-1.5.0-source.zip
```

或使用支持 `sha256sum -c SHA256SUMS.txt` 的环境。

## 许可证与致谢

本项目使用 **GPL-3.0-only**，完整文本见 [LICENSE](LICENSE) 与 `bridge/resources/LICENSE`。

- `Row`、`Toolbar`、`Search` 改编自 Pindour 的 `WCatppuccinModule`、`WCatppuccinTopBar`、`WCatppuccinSearch`（Catppuccin Addon 2.1.0，GPLv3）：<https://github.com/X-C-0/Catppuccin-Addon>
- Minecraft `1.21.11` 构建在运行时使用 Meteor Client 与 Catppuccin Screenshot；`1.21.1` 与 `1.21.4` 使用独立渲染器。
- Slime 模块注册表、设置、快捷键与自定义编辑器归 SlimefunHelper 所有。
- 本仓库不包含 Minecraft、SlimefunHelper、Meteor、主题插件的原始 JAR，也不包含用户配置、语言文件或游戏标志；详见 `bridge/resources/NOTICE.md`。
