# 字母工坊 · LetterCraft

> 把物品的英文名拆成字母，再用字母把物品拼回来。
> 简体中文 | [English](README.en.md)

[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)
![Minecraft](https://img.shields.io/badge/Minecraft-1.20.1-informational)
![Forge](https://img.shields.io/badge/Forge-47.1.3-informational)
![Version](https://img.shields.io/badge/version-0.5.0-blue)
[![build](https://github.com/GHFoxmy/LetterCraft/actions/workflows/build.yml/badge.svg)](https://github.com/GHFoxmy/LetterCraft/actions/workflows/build.yml)

LetterCraft 是一个 Minecraft 模组：**字母分解工作台**按物品的官方英文名把它拆成一个个字母物品，
**字母合成工作台**再把这些字母按顺序摆好、拼回原来的物品。顺序是判定条件之一，`ELPPA` 拼不出苹果。

词表由脚本从原版数据生成，当前收录 **1234 条配方，覆盖 1254 个原版物品**（原版注册表共 1255 个，仅 `air` 未收录）。

最新版本下载见 [Releases](https://github.com/GHFoxmy/LetterCraft/releases)。

## 目录

- [功能特性](#功能特性)
- [环境要求](#环境要求)
- [安装](#安装)
- [快速上手](#快速上手)
- [配置](#配置)
- [词表与数据](#词表与数据)
- [从源码构建](#从源码构建)
- [项目结构](#项目结构)
- [自检命令](#自检命令)
- [文档](#文档)
- [许可证](#许可证)

## 功能特性

- **字母分解工作台**：放入物品后点击「分解」，整组物品按官方英文名拆成对应数量的字母。
- **字母合成工作台**：按单词顺序摆放字母后点击「合成」，每点击一次消耗每格 1 个字母；按住 `Shift` 点击则一次合成到上限（受字母槽次数与成果槽容量限制）。纸条实时显示拼写结果、候选条数与可合成次数。
- **字母储存袋**：26 种字母各自计数，容量视为无限；右键取出最近存入的字母（后进先出），潜行右键收纳背包内全部字母。
- **配方书**：合成台右侧的独立面板，按原版分类（食物/药品/战斗/红石/工具/材料/方块）分页展示词表，字母充足时高亮，点击可自动摆盘；同一条目再次点击会在每格各加一份，一次合成多份。面板顶部带搜索框（支持光标、选中与复制粘贴），输入物品名或单词片段即可跨分类查找；搜索框右侧的「只显示可合成」开关可把列表收窄到当前字母够用的条目，回车直接摆好第一条可合成的配方。
- **界面与原版工作台一致**：面板、槽位、纸条、箭头按统一几何常量实时绘制；玩家背包与快捷栏直接铺原版 `inventory.png` 的对应段，打开工作台时的物品栏和原版工作台完全一样，只有工作方块本身不同。
- **斧头挖掘**：两个工作台并入 `minecraft:mineable/axe` 标签，用斧头挖得更快，徒手也能挖下并掉落内容物。
- **创造专属物品只在创造模式可合成**：基岩、屏障、命令方块、刷怪蛋、收纳袋等条目照常分解、照常显示，但在生存与冒险模式下合成会被拦下并提示原因；配置项 `creativeCraftable` 可整体关闭这条限制。
- **药水、附魔书、成书这类只认内容的物品不能合成**：它们的价值全在数据组件里，字母只能拼出空壳，因此只允许分解。

## 环境要求

| 项目 | 版本 |
| --- | --- |
| Minecraft | 1.20.1 |
| Forge / NeoForge | 47.1.x（NeoForge 47.x 兼容） |
| Java | 17 |

## 安装

1. 安装 Minecraft 1.20.1 与 Forge 47.1.x。
2. 将 `lettercraft-0.5.0.jar` 放入游戏目录的 `mods/` 文件夹。
3. 启动游戏，在创造模式物品栏的「字母工坊」分类中可见全部物品。

## 快速上手

### 合成配方

| 物品 | 配方 | 材料 |
| --- | --- | --- |
| 字母分解工作台 | 中列上下与左右为木板，正中为书 | 木板 ×4 + 书 ×1 |
| 字母合成工作台 | 四角与四边中为木板，内四边为纸，正中为工作台 | 木板 ×4 + 纸 ×4 + 工作台 ×1 |
| 字母储存袋 | 8 格皮革围一圈，正中为线 | 皮革 ×8 + 线 ×1 |

木板使用 `#minecraft:planks` 标签，任意木材均可。

### 玩法流程

1. 制作字母分解工作台，放入物品并点击「分解」。例如 1 个苹果拆成 1 个 A、2 个 P、1 个 L、1 个 E。
2. 制作字母合成工作台，按 `A P P L E` 的顺序把字母放入格子，点击「合成」得到苹果。
3. 字母数量较多时使用字母储存袋收纳，合成台与配方书会自动读取袋内字母。

### 界面说明

- 合成台字母格数量随词表中最长单词变化，当前为 **34 格**（12 + 12 + 10，末行居中），面板尺寸 252 × 224。
- 每行最多 12 格，宽度因此固定，超长单词自动换行。
- 配方书位于合成台右侧，展开时界面整体左移以保持居中。
- 配方书搜索框右侧的开关只影响列表显示，不改变配方本身；关闭后恢复显示全部条目。
- 悬停任意已收录物品，提示框会显示其官方英文名、字母数与分类。

## 配置

配置文件位于 `config/lettercraft-common.toml`：

| 配置项 | 类型 | 默认值 | 说明 |
| --- | --- | --- | --- |
| `creativeCraftable` | boolean | `true` | 创造/命令专属物品（基岩、刷怪蛋、命令方块、收纳袋等）能否合成。默认只有创造模式能合成，生存与冒险会被拦下；设为 `false` 时任何模式都不能合成，词表与配方书仍保留这些条目。 |

## 词表与数据

词表文件为 `src/main/resources/assets/lettercraft/words.json`，由脚本从原版 `en_us.json` 与物品注册表生成，不是手写清单。

| 指标 | 数值 |
| --- | ---: |
| 原版注册表物品 | 1255 |
| 收录物品 | 1254 |
| 配方条数 | 1234 |
| 其中创造专属 | 103 |
| 最长单词 | 34 个字母 |

- 同一显示名对应多个物品时（15 张音乐唱片、5 种旗帜图案），使用 `aliases` 归并为一条主记录。
- 单词长度限制为 2–34 个字母，仅保留 A–Z。

## 从源码构建

需要 JDK 17：

```bash
./gradlew build
```

产物位于 `build/libs/lettercraft-0.5.0.jar`，已重混淆至 SRG 名，可直接放入 `mods/`。

Windows 上无需额外处理；Linux 与 macOS 若提示 `Permission denied`，改用 `bash ./gradlew build`，或先执行 `chmod +x gradlew`。

```bash
./gradlew runServer   # 启动开发服务器
./gradlew runClient   # 启动开发客户端
```

## 项目结构

```text
lettercraft/
├── build.gradle / settings.gradle / gradle.properties
├── gradlew / gradlew.bat / gradle/wrapper/
├── docs/                                  设计与验收文档
└── src/main/
    ├── java/io/github/ghfoxmy/lettercraft/
    │   ├── LettercraftMod.java            模组入口
    │   ├── common/                        界面几何常量、配置
    │   ├── registry/                      方块、物品、方块实体、菜单、创造分类注册
    │   ├── block/  block/entity/          工作台方块与容器方块实体
    │   ├── menu/                          两个工作台的容器菜单
    │   ├── client/  client/screen/        客户端界面与配方书面板
    │   ├── item/                          字母储存袋物品
    │   └── util/                          词表、字母计算、分解与合成逻辑、数据存取
    └── resources/
        ├── META-INF/mods.toml
        ├── assets/lettercraft/            词表、语言文件、模型与贴图
        └── data/lettercraft/              配方、掉落表、进度
```

## 自检命令

拥有 2 级权限的玩家可在服务器执行：

```text
/lettercraft check
```

该命令遍历词表，验证「单词 → 按顺序摆字母 → 还原为同一物品」的完整链路，并检查顺序判定、整组分解、堆叠合成、同名别名、创造专属标记、格位容量与储存袋行为；0.5.0 起还检查合成规则（变体敏感物品不可合成、创造专属物品在非创造模式被拦截），最后输出统计摘要。

## 文档

| 文档 | 内容 |
| --- | --- |
| [docs/01-功能介绍.md](docs/01-功能介绍.md) | 玩法与界面细节 |
| [docs/02-文件清单.md](docs/02-文件清单.md) | 代码结构、数据格式与构建方式 |
| [docs/03-覆盖率盘点.md](docs/03-覆盖率盘点.md) | 词表覆盖率统计（脚本生成） |
| [docs/04-验收报告-0.2.0.md](docs/04-验收报告-0.2.0.md) | 0.2.0 的构建与自检记录 |
| [CHANGELOG.md](CHANGELOG.md) | 版本变更记录 |

## 许可证

本项目使用 [MIT 许可证](LICENSE)。提交代码前请阅读 [贡献指南](CONTRIBUTING.md)。
