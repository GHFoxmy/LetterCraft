# AGENTS.md

面向在本仓库里工作的自动化助手。给人看的贡献说明在 [CONTRIBUTING.md](CONTRIBUTING.md)，
文件增删的完整规范在 [docs/05-项目规范.md](docs/05-项目规范.md)。

## 动文件之前

- 新增、移动、删除文件前，先读 `docs/05-项目规范.md` 的「新增文件前先问五个问题」与
  「删除或移动文件前的检查」，并按上表选落点。
- 仓库只放源码。构建产物、日志、脚本、第三方 jar、原版资源一律不入库。
- 改动涉及文件清单时，同步更新 `docs/02-文件清单.md`；涉及玩法行为时更新 `docs/01-功能介绍.md`。

## 构建与验证

```bash
./gradlew build          # 编译、打包，产物在 build/libs/lettercraft-<版本>.jar
./gradlew runServer      # 起开发服务端，进游戏后执行 /lettercraft check
```

- `/lettercraft check` 输出里的问题条数必须为 0，这是玩法链路的自检入口。
- 界面改动没有自动化测试，只能靠游戏内肉眼确认槽位与绘制元素对齐，说明里要写清没验过的部分。

## 结构要点

- 包根 `io.github.ghfoxmy.lettercraft`：`registry` 注册、`block`/`block/entity` 方块与容器、
  `menu` 服务端槽位、`client/screen` 绘制与交互、`util` 玩法逻辑（仅服务端）、`common` 共享常量与配置、
  `compat` 第三方模组兼容层。
- 界面坐标唯一来源是 `common/GuiLayout`，菜单与界面不得各自写常量。
- 词表 `assets/lettercraft/words.json` 由原版数据生成，不手工编辑；语言键中英两份必须一致。
- `compat` 下的类只被第三方模组的插件扫描加载，缺失该模组时不会被触及，因此可与主 jar 共存。

## 约定

- 编码 UTF-8（无 BOM），换行 LF；缩进：Java 用 Tab 宽 4，资源与文档用 2 空格。
- 注释与文档用简体中文陈述句，说明约束与原因，不写开发过程。
- 版本号在 `build.gradle` 与 `src/main/resources/META-INF/mods.toml` 两处，必须一致。
- 许可证 MIT，提交即视为同意。
