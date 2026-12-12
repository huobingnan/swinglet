# Git 工作流

> 本工程从 2026-12-12 起使用 Git 管理变更。

## 基本约定

- 主分支：`main`
- 每次**独立、可描述的变更**提交一次，不要把多个无关改动混在同一个 commit。
- 提交前至少运行：

```bash
./gradlew clean build
```

- 只提交源码、构建脚本、文档和必要的静态资源。
- 不提交 `.gradle/`、`.gradle-home/`、`build/`、`.idea/`、`out/` 等生成物。

## Commit message

使用简单的前缀：

| 前缀 | 用途 |
| :--- | :--- |
| `feat:` | 新组件、新 API、新能力 |
| `fix:` | 修复缺陷 |
| `refactor:` | 不改变行为的结构调整、包移动、重命名 |
| `test:` | 新增或调整测试 |
| `docs:` | 文档、截图、规划 |
| `chore:` | 构建、依赖、仓库配置 |

示例：

```text
feat: add invert selection to multi-select combo box
fix: keep search text focused in multi-select popup
refactor: flatten builder and component packages
docs: document package structure
```

## 查看与回退

```bash
git status
git log --oneline --decorate --graph
git show <commit>
git revert <commit>
```

- 未提交的改动用 `git diff` 查看。
- 已经提交但需要撤销的变更优先用 `git revert`，不要直接改写公共历史。
