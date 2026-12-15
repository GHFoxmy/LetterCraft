# 贡献指南

## 环境

- JDK 17
- Minecraft 1.20.1 + Forge 47.1.x
- 使用仓库自带的 Gradle Wrapper，无需单独安装 Gradle

```bash
./gradlew build        # 编译并打包
./gradlew runClient    # 启动开发客户端
./gradlew runServer    # 启动开发服务端
```

## 提交前检查

1. `./gradlew build` 通过。
2. 在开发服务端执行 `/lettercraft check`，输出中问题条数为 0。
3. 涉及界面改动时，进入游戏确认槽位与绘制元素对齐。
4. 修改 `words.json` 时，同步更新 `docs/03-覆盖率盘点.md` 中的统计数字。

## 代码规范

- 缩进使用制表符（Tab），宽度 4；资源与文档使用 2 空格。
- 文件编码 UTF-8，换行 LF。
- 注释与文档使用简体中文，采用陈述句说明约束与原因，不记录开发过程或个人判断。
- 界面坐标只在 `common/GuiLayout` 中定义，菜单与界面不得各自维护常量。
- 游戏逻辑（分解、合成、储存袋读写）放在 `util` 包，并且只在服务端执行。
- 公共 API 需提供 Javadoc，方法名使用动词或动词短语，避免无意义缩写。

## 提交信息

采用 `类型: 简述` 的形式，类型取 `feat`、`fix`、`docs`、`refactor`、`build`、`chore` 之一，例如：

```text
feat: 支持按分类过滤配方书
fix: 修复储存袋取空后顺序表未清理
docs: 补充 0.2.0 验收报告
```

## 版本号

自 1.0.0 起进入正式序列：`x` 表示主版本（改动规则语义、词表格式才升），`y` 表示向后兼容的功能与修复，
`z` 表示纯修复。`build.gradle` 与 `src/main/resources/META-INF/mods.toml` 中的版本号必须一致。

0.x.y 开发序列的约定（历史）：`y` 表示功能与修复，`x` 表示里程碑。

## 许可证

提交代码即表示同意以本仓库的 [MIT 许可证](LICENSE) 授权。
