# 简易微博 - Git 工作流规范

## 1. 分支策略

### 1.1 分支类型

| 分支类型 | 命名规范 | 用途说明 |
| :--- | :--- | :--- |
| **main** | `main` | 主分支，用于生产环境部署 |
| **develop** | `develop` | 开发分支，集成所有功能开发 |
| **feature** | `feature/xxx` | 功能特性分支，开发新功能 |
| **bugfix** | `bugfix/xxx` | 修复分支，修复线上或测试环境问题 |
| **hotfix** | `hotfix/xxx` | 紧急修复分支，修复生产环境严重问题 |
| **release** | `release/x.x.x` | 发布分支，准备版本发布 |

### 1.2 分支生命周期

```mermaid
graph TD
    A[main] --> B[develop]
    B --> C[feature/xxx]
    C --> B
    B --> D[release/x.x.x]
    D --> A
    D --> B
    A --> E[hotfix/xxx]
    E --> A
    E --> B
```

---

## 2. 工作流程

### 2.1 开发新功能流程

```mermaid
flowchart LR
    A[从 develop 拉取最新代码] --> B[创建 feature 分支]
    B --> C[开发实现功能]
    C --> D[提交代码]
    D --> E[推送到远程仓库]
    E --> F[创建 Pull Request]
    F --> G[Code Review]
    G --> H{审核通过?}
    H -->|是| I[合并到 develop]
    H -->|否| J[修改代码]
    J --> D
    I --> K[删除 feature 分支]
```

**步骤说明：**

1. **拉取最新代码**
   ```bash
   git checkout develop
   git pull origin develop
   ```

2. **创建 feature 分支**
   ```bash
   git checkout -b feature/user-login
   ```

3. **开发并提交**
   - 每个 commit 应该是一个独立的逻辑单元
   - 提交信息遵循规范（见第4节）

4. **推送分支**
   ```bash
   git push origin feature/user-login
   ```

5. **创建 Pull Request**
   - 目标分支选择 `develop`
   - 填写清晰的 PR 描述

6. **Code Review**
   - 至少需要 1 位 reviewer 审核通过

7. **合并并删除分支**
   - 使用 squash merge 合并
   - 删除本地和远程分支

### 2.2 发布流程

```mermaid
flowchart LR
    A[从 develop 创建 release 分支] --> B[版本号更新]
    B --> C[测试验证]
    C --> D[修复问题]
    D --> C
    C --> E{测试通过?}
    E -->|是| F[合并到 main]
    F --> G[打 Tag]
    G --> H[部署到生产环境]
    H --> I[合并到 develop]
    I --> J[删除 release 分支]
```

**步骤说明：**

1. **创建 release 分支**
   ```bash
   git checkout -b release/1.0.0
   ```

2. **更新版本号**
   - 修改 `pom.xml` 中的版本号
   - 更新 CHANGELOG.md

3. **测试验证**
   - 进行完整的回归测试

4. **合并到 main**
   ```bash
   git checkout main
   git merge --no-ff release/1.0.0
   ```

5. **打 Tag**
   ```bash
   git tag -a v1.0.0 -m "Release version 1.0.0"
   git push origin v1.0.0
   ```

6. **合并到 develop**
   ```bash
   git checkout develop
   git merge --no-ff release/1.0.0
   ```

### 2.3 紧急修复流程（Hotfix）

```mermaid
flowchart LR
    A[从 main 创建 hotfix 分支] --> B[修复问题]
    B --> C[测试验证]
    C --> D[合并到 main]
    D --> E[打 Tag]
    E --> F[部署到生产环境]
    F --> G[合并到 develop]
    G --> H[删除 hotfix 分支]
```

**步骤说明：**

1. **创建 hotfix 分支**
   ```bash
   git checkout main
   git checkout -b hotfix/fix-critical-bug
   ```

2. **修复问题并测试**

3. **合并到 main**
   ```bash
   git checkout main
   git merge --no-ff hotfix/fix-critical-bug
   ```

4. **打 Tag**
   ```bash
   git tag -a v1.0.1 -m "Hotfix: fix critical bug"
   git push origin v1.0.1
   ```

5. **合并到 develop**
   ```bash
   git checkout develop
   git merge --no-ff hotfix/fix-critical-bug
   ```

---

## 3. Commit 规范

### 3.1 Commit 格式

```
<type>(<scope>): <subject>

<body>

<footer>
```

### 3.2 Type 类型说明

| Type | 说明 | 示例 |
| :--- | :--- | :--- |
| **feat** | 新增功能 | `feat(user): 实现用户登录功能` |
| **fix** | 修复bug | `fix(weibo): 修复微博列表加载失败` |
| **docs** | 文档更新 | `docs: 更新API文档` |
| **style** | 代码格式（不影响逻辑） | `style: 格式化代码` |
| **refactor** | 代码重构 | `refactor: 优化数据库查询` |
| **test** | 测试相关 | `test: 添加单元测试` |
| **chore** | 构建/工具相关 | `chore: 更新依赖版本` |

### 3.3 Scope 说明

| Scope | 说明 |
| :--- | :--- |
| user | 用户模块 |
| weibo | 微博模块 |
| comment | 评论模块 |
| like | 点赞模块 |
| api | API接口 |
| frontend | 前端页面 |
| backend | 后端逻辑 |
| config | 配置文件 |

### 3.4 示例

```
feat(user): 实现用户注册功能

- 添加注册接口
- 实现密码加密存储
- 添加邮箱格式校验

Closes #123
```

---

## 4. Code Review 流程

### 4.1 PR 提交规范

1. **PR 标题**：清晰描述变更内容
   - 格式：`<type>: <description>`
   - 示例：`feat(weibo): 添加微博发布功能`

2. **PR 描述**：
   - 变更目的
   - 实现方案
   - 测试方式
   - 相关 Issue 链接

3. **PR 检查清单**：
   - [ ] 代码已通过编译
   - [ ] 已添加必要的单元测试
   - [ ] 已更新相关文档
   - [ ] 无遗留调试代码

### 4.2 Reviewer 职责

1. **代码质量**：检查代码规范、可读性、性能
2. **业务逻辑**：验证实现是否符合需求
3. **安全性**：检查潜在安全问题
4. **测试覆盖**：确认测试用例充分

### 4.3 Review 反馈规范

| 标签 | 含义 | 处理方式 |
| :--- | :--- | :--- |
| **blocker** | 阻塞问题，必须修复 | 修复后重新审核 |
| **critical** | 严重问题，建议修复 | 评估后决定是否修复 |
| **major** | 重要改进建议 | 建议修复 |
| **minor** | 小改进建议 | 可选择性修复 |
| **nit** | 格式/风格问题 | 建议统一风格 |

---

## 5. 代码规范

### 5.1 Java 代码规范

- 遵循 Spring Boot 编码规范
- 使用 4 空格缩进
- 文件名使用 PascalCase（如 `UserController.java`）
- 方法名使用 camelCase
- 常量使用 UPPER_SNAKE_CASE

### 5.2 JavaScript/Vue 代码规范

- 遵循 Vue 官方编码规范
- 使用 2 空格缩进
- 组件名使用 PascalCase
- 文件命名使用 kebab-case（如 `weibo-card.vue`）

### 5.3 Git 协作规范

1. **每天同步**：每天至少 pull 一次 develop 分支
2. **及时推送**：完成一个功能点后及时 push 到远程
3. **冲突处理**：遇到冲突时及时解决
4. **分支清理**：功能合并后及时删除本地和远程分支

---

## 6. 版本号规范

使用语义化版本（Semantic Versioning）：

```
主版本号.次版本号.修订号
```

| 版本号 | 变更场景 |
| :--- | :--- |
| **主版本号** | 不兼容的 API 变更 |
| **次版本号** | 新增功能（向后兼容） |
| **修订号** | Bug 修复（向后兼容） |

**示例：**
- `v1.0.0` - 初始版本
- `v1.1.0` - 新增功能
- `v1.1.1` - 修复 Bug
- `v2.0.0` - API 不兼容变更

---

## 7. 常用 Git 命令

```bash
# 查看分支
git branch -a

# 切换分支
git checkout <branch-name>

# 创建并切换分支
git checkout -b <branch-name>

# 拉取远程分支
git pull origin <branch-name>

# 推送本地分支
git push origin <branch-name>

# 删除本地分支
git branch -d <branch-name>

# 删除远程分支
git push origin --delete <branch-name>

# 查看提交历史
git log --oneline

# 合并分支
git merge <branch-name>

# 撤销未提交的更改
git checkout .

# 回退到指定提交
git reset --hard <commit-hash>
```