# AGENTS.md

## 本地代码仓库

- 仓库按 `S:\workspace\github\<owner>\<repo>` 存放；目录约定、自有项目清单与可参考的第三方克隆见上级
  `S:\workspace\github\shijianjs\AGENTS.md`（本仓库的 `../AGENTS.md`），查资料前先读它。
- 上游资料一律读本地克隆，**不要访问 `raw.githubusercontent.com`，也不要用网页抓取 GitHub**：本机所在的
  国内网络访问这些域名经常超时。

以下 GitHub 仓库已克隆到本地，需要查阅源码时直接读本地目录，不要重新克隆：

- `S:\workspace\github\JetBrains\kotlin-toolchain`
- `S:\workspace\github\JetBrains\kotlin-wrappers`
- `S:\workspace\github\JetBrains\kotlin-web-site`
- `S:\workspace\github\iconify\iconify`（`iconify-icon` Web Component 源码在 `iconify-icon/icon`）
- `S:\workspace\github\iconify\tools`（`@iconify/tools` 源码在 `@iconify/tools/src`）

## 拉取 GitHub 仓库

需要反复阅读 GitHub 上的仓库（多个文件、多轮检索）时，优先用 `gh` 把它克隆到 `S:\workspace\github\<owner>\<repo>` 再读本地文件，不要用 WebFetch 逐个页面抓取：

```bash
gh repo clone <owner>/<repo> S:/workspace/github/<owner>/<repo>
```

克隆前先确认 `S:\workspace\github\<owner>\<repo>` 是否已存在；已存在时直接用 `git -C <path> pull` 更新。

## 模块结构

- `ktjs-iconify-types`：`@iconify/types` 类型声明，无运行时依赖。
- `ktjs-iconify-utils`：`@iconify/utils`，浏览器可用，测试跑 Chromium。
- `ktjs-iconify-tools`：`@iconify/tools`，仅 Node.js；ESM-only 的导入方式见 [ktjs-iconify-tools/AGENTS.md](ktjs-iconify-tools/AGENTS.md)。
- `ktjs-iconify-icon`：`iconify-icon` Web Component。
- `demo`：GitHub Pages 演示站点，不属于发布模块，组装方式见「演示页面与 GitHub Pages」。

新增 wrapper 项目时，按「上游发版节奏」而不是「npm 包数量」划分子模块：上游版本号相同、总是一起发版的包（例如一组 Vaadin Web Component）放在同一个 Gradle 模块里，避免每个包都产生一个 Maven 版本和一次 Central 发布。终端应用打包时本来就会摇树，模块内多出的声明不会进入最终产物。

## 以本仓库为模板创建新的 wrapper 项目

本节回答两件事：新项目从头到尾要做哪些事；本仓库适不适合直接点 GitHub 的 **Use this template**。

### 结论：不要把本仓库直接设为 GitHub Template

本仓库只有「构建配置 + 发布流水线 + 文档骨架」是通用的，其余是 Iconify 域内容：四个 `ktjs-iconify-*` 模块、
demo 的图标加载示例、`scripts/hub-release.py` 里写死的 `io/github/shijianjs`、README 的模块表、
`AGENTS.md` 里大量 Iconify 专属说明。直接当模板会有三个问题：

- 生成的新仓库要删掉大半文件，且删漏一处（例如 POM 的 `url`、`GROUP_PATH`）不会编译失败，只会在发布时才暴露。
- GitHub 的 template 只复制一次快照，本仓库后续修掉的坑（锁文件、发布额度、ESM 导入）不会回流到新项目。
- 历史提交、`wrapper-revisions.properties`、hub 注册都带原有项目身份，混在新项目里容易误发。

推荐方案：单独维护一个只含脚手架的模板仓库 [`shijianjs/ktjs-wrapper-template`](https://github.com/shijianjs/ktjs-wrapper-template)
（占位符 + `scripts/init-wrapper-project.py` 负责替换并生成第一个模块），本仓库退化为「参考实现」。
短期内只做一两个项目时，也可以直接 `git clone` 本仓库后按下一节改名，但要把改动做成一次性提交并写进新仓库的 `AGENTS.md`。
只有在「有人愿意长期维护模板仓」时，再把模板仓打开 Settings → Template repository；不要给本仓库打开这个开关。

### 1. 先划分模块

- 按上游发版节奏分组：同一个 npm 版本号、总是一起发版的包放一个模块（如一组 Vaadin Web Component）。
- 类型声明单独成一个 types 模块——它不依赖运行时，其他模块用 `api(project(...))` 暴露。
- 只有 Node.js 可用的包和浏览器包分模块，因为测试运行时不同（`nodejs()` vs `browser { test { chromium() } }`）。
- 模块名前缀统一（本仓库是 `ktjs-iconify-`）。这个前缀同时是发布过滤条件，见下一节。

### 2. 复制什么、删什么

保留并改造：

- 根：`settings.gradle.kts`、`build.gradle.kts`、`gradle.properties`、`detekt.yml`、`.gitignore`、
  `gradlew` / `gradlew.bat` / `gradle/wrapper/`、`LICENSE`、`README.md` / `README.zh-CN.md`。
- 版本与发布：`package.json`、`wrapper-revisions.properties`、`scripts/hub-release.py`。
- CI：`.github/workflows/ci.yml`、`pages.yml`、`release.yml`、`.github/dependabot.yml`。
- 每个模块：`build.gradle.kts`、`README.md` / `README.zh-CN.md`、`src/jsMain`、`src/jsTest`。
- demo：只保留页面骨架、`build.gradle.kts`、`src/jvmTest/` 的端到端测试框架，示例内容全部重写。

删除或重建：

- 所有 `ktjs-iconify-*` 目录和对应 `include(...)`；不要留空模块「等以后用」。
- `kotlin-js-store/package-lock.json`：必须删掉后由 Gradle 重新生成，否则锁的是旧依赖树。
- `build/`、`.gradle/`、`.kotlin/`、`node_modules/` 等本地产物。
- demo 里与旧域内容绑定的断言（本仓库 `demo/src/jvmTest/kotlin/demo/e2e/DemoPageTest.kt` 断言了英文/中文
  标题、图标数量和 `localStorage` key），改页面时必须同步改这些断言。
- `AGENTS.md` 的 Iconify 专属章节：模块结构、演示页、发布说明里的项目身份；通用的「浏览器 DOM 类型体系」
  「Kotlin/JS 模块格式与测试运行时」「UI 编程约定」「版本约定」「文档约定」原样保留。

### 3. 改项目身份（按文件清单逐项过）

| 文件 | 需要改的内容 |
| --- | --- |
| `settings.gradle.kts` | `rootProject.name`、`include(...)` 列表 |
| `build.gradle.kts` | `publishedGroup`；Dokka 的 `dependencies { dokka(project(...)) }` 与 `moduleName`；三处 `name.startsWith("ktjs-iconify-")`（Dokka、发布、`printPublishedVersions`）；POM 的 `description` / `url` / `inceptionYear` / `licenses` / `developers` / `scm`；`pagesSite` 的来源模块；不需要的 `NpmExtension.override(...)` |
| `package.json` | `name` 改成 `<prefix>-npm-versions`；`dependencies` 换成新上游包 |
| `wrapper-revisions.properties` | 每个发布模块一行，首次写 `1`；删掉所有旧模块 |
| `scripts/hub-release.py` | `GROUP_PATH` 常量与 `Coordinate.coordinate` 里的 `io.github.<owner>` |
| `.github/workflows/release.yml` | `HUB_REPOSITORY`（跨项目汇总仓）、release 输入示例、签名 secret 名保持不变即可 |
| `.github/dependabot.yml` | npm 的 `groups.patterns`（旧的 `iconify` 组换成新上游包前缀） |
| `demo/src/jsMain/kotlin/demo/Main.kt` | `GITHUB_URL`、`LANGUAGE_STORAGE_KEY`、示例数据 |
| `demo/src/jsMain/kotlin/demo/Strings.kt` | 中英文文案 |
| `demo/src/jsMain/resources/index.html` | `<title>`、`description` |
| `demo/src/jvmTest/kotlin/demo/e2e/DemoPageTest.kt` | 标题文案断言、`localStorage` key、页面结构断言 |
| `README.md` / `README.zh-CN.md`、各模块 README | 标题、模块表、Maven 坐标、徽章、站点链接 |
| `LICENSE` | 版权人 |
| `AGENTS.md` | 本地仓库路径、模块结构、发布/演示页章节里的项目名与地址 |

改完先自查残留：`rg -i "iconify|shijianjs|ktjs" --glob '!kotlin-js-store/**'`。POM 的 `url` 与 `scm.url`
必须是新仓库地址，klibs.io 靠它关联源码。

### 4. 新增一个模块

模块脚本从本仓库的 `ktjs-iconify-utils/build.gradle.kts` 复制，只改 `npmVersions.getValue(...)`、`description`、
测试目标与依赖。固定结构：

```kotlin
version = "$upstreamVersion-kt.$wrapperRevision"   // 从根项目 extra 读取，禁止硬编码
kotlin {
    js {
        useEsModules()
        browser { @OptIn(ExperimentalJsTestDsl::class) test { chromium() } }  // 或 nodejs()
    }
    sourceSets {
        jsMain.dependencies { implementation(npm("<pkg>", upstreamVersion)) }
        jsTest.dependencies { implementation(kotlin("test")) }
    }
}
```

- 源码放 `src/jsMain/kotlin/<package>/`，测试放 `src/jsTest/kotlin/<package>/`，包名不要沿用 `iconify`。
- 浏览器 API 一律用 `kotlin-browser` 的 `web.*` 类型；DOM 模块加 `api("org.jetbrains.kotlin-wrappers:kotlin-browser:<version>")`。
  公开 API 禁止出现 `org.w3c.dom.*` / `kotlinx.browser.*`（Detekt 会拦 import）。
- Web Component 的标签名按 `web.html.HtmlTagName` 风格集中到一个 `object XxxTagName { inline val xxx: TagName<XxxElement> }`。
- `@JsModule` 按 ESM 语义写：只有具名导出的包用 `external object` + 具名属性；ESM-only 的 Node 包写子路径
  （如 `@iconify/tools/lib/index.js`）。理由见「Kotlin/JS 模块格式与测试运行时」。
- 在 `wrapper-revisions.properties` 加一行（模块名与 `wrapper-revisions.properties` 的 key、`package.json`
  的依赖名三者必须对得上），并在 `settings.gradle.kts` 中 `include`。
- 每个对外声明都要有 KDoc，内容以上游源码/README 为准；同时补模块的中英文 README。

### 5. npm 与锁文件

`package.json` 是 npm 版本的唯一来源，模块里的 `npm(...)` 由它推导。第一次构建和任何依赖变化后：

```bash
./gradlew kotlinNpmInstall
./gradlew kotlinUpgradePackageLock
```

提交 `kotlin-js-store/package-lock.json`。不要手改锁文件，也不要在 `kotlin-js-store` 下放 `package.json`。
`gradle.properties` 里 `kotlin.js.yarn=false` 表示统一用 npm（Node 由插件下载）。

### 6. 首次构建与本地验收

按顺序跑，全部通过再推：

```bash
./gradlew build
./gradlew printPublishedVersions        # 确认每个模块的 {上游版本}-kt.1
./gradlew pagesSite
./gradlew :demo:e2eTest                 # Playwright 浏览器由 kotlinInstallPlaywrightBrowsers 安装
```

发布链路在本地不碰网络预演一遍（签名密钥按「发布到 Maven Central」一节准备）：

```bash
ORG_GRADLE_PROJECT_signingInMemoryKey=... \
ORG_GRADLE_PROJECT_signingInMemoryKeyPassword=... \
./gradlew :<module>:publishAllPublicationsToHubStagingRepository
python3 scripts/hub-release.py --project <owner>/<repo> --release release-1 \
  --module <module>=<version> --repository . \
  --archives build/hub-release/archives --registrations build/hub-release
```

检查 `build/hub-release/archives/*.tar.xz`：每个归档只含一个 Maven 坐标、含 `.asc`、不含 `.md5` / `.sha1`。
还可以用 hub 的 `collect.py --local` + `stage.py` 做离线预检。

### 7. 仓库一次性设置

- Central Portal：验证 `io.github.<owner>` namespace（GitHub 方式，用户名对得上）。
- Secrets：`MAVEN_CENTRAL_SIGNING_KEY`、`MAVEN_CENTRAL_SIGNING_KEY_PASSWORD`、`HUB_RELEASE_TOKEN`
  （fine-grained PAT：hub 的 Contents + Actions 读写）。hub 侧配置 Central User Token 与 `maven-central` environment。
- Settings → Pages：Source 选 **GitHub Actions**；站点地址同步到两个 README 与 demo 导航。
- 若沿用 hub：**新增 KMP 模块产生新的 `*-js` 坐标时，先在 hub 的 `artifactOverrides` 补 `jar: false` 并关闭
  `verifyPom`**，否则 hub 整批失败。
- 第一次发布用 `release-1` 并把所有模块列进 `modules`；之后只列修订号变化的模块。

### 8. 模板改进怎么回流

模板仓库只放通用脚手架和通用规则；领域知识（本仓库的 Iconify 用法、Vaadin 的组件约定）写在各自仓库的
`AGENTS.md`，不要回灌模板。升级项目时从模板仓 `git diff` 取变更，人工 cherry-pick；不要反向把项目仓当模板源，
否则通用配置会被某个项目的特例污染。

## 类型安全封装

上游类型到 Kotlin 类型的完整对照与写法整理在技能 `ktjs-type-mapping`，本仓库已安装到
[`.agents/skills/ktjs-type-mapping/`](.agents/skills/ktjs-type-mapping/SKILL.md)（入口 `SKILL.md`，
完整规范在其 `references/type-mapping.md`）：联合类型的同名工厂模式、字符串字面量的
`sealed external interface` + 常量对象、`web.cssom` / `web.canvas` 值类型、`js.objects.unsafeJso`、
上游 mixin 与 Kotlin 公共基接口的取舍、`JsAny` / `dynamic` 的边界、上游 `Omit<...> & { ... }` /
`data` 收窄 / 元组 / `T | "none"` 这些 Kotlin 表达不了的写法的固定处理方式、包与文件划分、落地检查
清单和反模式速查。新增或修改 wrapper 声明前先读它。

该技能由 [`shijianjs/dev-agent-skills`](https://github.com/shijianjs/dev-agent-skills) 统一维护，
所有 `ktjs-*` 仓库共用同一份。**不要在本仓库新建或手改副本**：要改内容就改 skill 仓库，再在本仓库执行
`npx skills update ktjs-type-mapping` 让副本与 `skills-lock.json` 同步；本机没有该技能时先执行
`npx skills add shijianjs/dev-agent-skills --skill ktjs-type-mapping`。

- 上游 `.d.ts` 声明了类型的成员必须映射成 Kotlin 类型：`any` / `unknown` / `object` 用 `kotlin.js.JsAny`
  （可空时 `JsAny?`），数组 / 集合 / 字典 / 日期 / Promise 映射到对应类型，回调按签名展开成 Kotlin 函数
  类型。
- `dynamic` 只留给「上游自己也没写类型、实现也无法推断」的情况，且要在 KDoc 里注明原因；上游写了
  `any` / `unknown` 就用 `JsAny`，不要用 `dynamic`。改到已有 `dynamic` 的声明时按上游 `.d.ts` 收紧，
  不要沿用旧的写法。退化到这两者之前，先按 `ktjs-type-mapping` 技能第 12 节过一遍。
- 字符串字面量用 `sealed external interface` + `Xxx(String)` 工厂 + 常量对象，不要用 `enum class`
  或 `const val` 字符串常量；CSS 语义字段优先用 `web.cssom` / `web.canvas` 现成类型。
- 普通对象用 `js.objects.unsafeJso`，不要自造 builder，也不要用 `js("({})")`。

## 浏览器 DOM 类型体系

统一使用 JetBrains `kotlin-browser`（`org.jetbrains.kotlin-wrappers:kotlin-browser`）的 `web.*` 类型，不要在公开 API 中混用 `org.w3c.dom.*`（Kotlin/JS 自带）或 `kotlinx.browser.*`：

- DOM 元素：`web.html.HTMLElement`
- 全局 document：`web.dom.document`
- 创建自定义元素：`document.createElement(IconifyIconTagName.iconifyIcon)`，无需 `unsafeCast`
- 自定义元素标签名参照 kotlin-browser 的 `web.html.HtmlTagName`，为 Web Component 提供同风格的 `object XxxTagName { inline val xxx: TagName<XxxElement> }`，把 `TagName` 字符串集中在一处，调用方直接用类型化常量

两套类型在运行时指向同一个对象，但编译器不视为同一类型；wrapper 的公开 API 一旦用 `org.w3c.dom.*`，kotlin-browser 项目就无法直接使用。

`build` / `check` 会执行 Detekt 的 `ForbiddenImport` 规则：根脚本为所有子模块应用 `dev.detekt` 并分析 `src`，根目录 `detekt.yml` 禁止 `org.w3c.dom.*` 与 `kotlinx.browser.*`。新增模块无需单独配置。该规则只拦截 import，代码里直接写全限定名（如 `kotlinx.browser.window`）不会被发现。

Detekt 版本固定为 `2.0.0-alpha.6`：1.23.8 在 JDK 25 下直接失败，而 2.0 alpha 明确支持 Kotlin 2.4 / Gradle 9 / JDK 25。升级时注意 2.0 的插件 ID 是 `dev.detekt`，规则配置项也已改名（如 `imports` → `forbiddenImports`）。

## Kotlin/JS 模块格式与测试运行时

- 所有 `js` 目标统一 `useEsModules()`，新增模块沿用，不要退回 CommonJS/UMD。klib 不携带
  moduleKind，消费方在链接时自行选择格式；这里的选择只影响本仓库的测试产物与 demo bundle。
- `@JsModule` 声明必须按 ESM 语义书写：`@file:JsModule` 的顶层函数/类会生成具名导入，安全；
  但顶层 `external val` 配 `@JsName` 会生成 default import，对只有具名导出的包
  （如 `iconify-icon`）必须写成 `@JsModule` + `external object` + 具名属性，见
  `ktjs-iconify-icon/src/jsMain/kotlin/io/github/shijianjs/ktjs/iconify/IconifyModule.kt`。
- 浏览器测试使用新版测试 DSL：`@OptIn(ExperimentalJsTestDsl::class) browser { test { chromium() } }`，
  由 Playwright 驱动并按需安装浏览器。Karma 已废弃，不要再新增 `testTask { useKarma { ... } }`。
- Node 侧的 `jsNodeTest` 同样按 ESM 产物运行。

## UI 编程约定

以下为维护者的通用 UI 编码偏好（源自 duckfn-docs-kit 的约定，只保留与具体项目无关的部分）。新增任何 UI 代码（本仓库的 Web Component 包装、演示页，以及由本仓库派生的 wrapper 项目）都按此执行；与具体模块绑定的细节不写在这里。
规范正文以 [`.agents/skills/ui-code-style/`](.agents/skills/ui-code-style/SKILL.md) 为准（由
[`shijianjs/dev-agent-skills`](https://github.com/shijianjs/dev-agent-skills) 分发），本节是它的摘要，只保留与具体项目无关的部分。

### 包划分：一个包一个概念

一个 API 放在它所属的概念下面，不按实现方式分类。只有存在明确的归属关系才建子包：父子级（一个类型与它的各种实现），或一对多（一张表与写它时的各种语法糖）。没有独立概念就不要重复分层，也不要为了目录整齐制造抽象层级。包名表达归属，文件名表达具体能力：不要让包结构蜕化成按文件类型、实现细节或代码规模划分的目录树。

### 保留模式：对原生 DOM 做面向对象封装

不要引入 React / Vue / Lit 的「状态 → render → 重建 DOM」模型。组件应表现为持有内部 DOM 对象的普通类，按以下优先级裁决（上面的赢）：

1. 保留 DOM 节点：节点长期存在，不随状态重建。
2. 类/对象字段持有 DOM 引用。
3. 直接修改 DOM：property / attribute / text / class / 事件监听。
4. 只做局部更新。
5. 必要时才替换局部集合。
6. 禁止整组件 re-render。
7. 禁止用响应式 state 驱动 render。
8. 禁止引入 Lit / React / Vue 等 UI runtime 或其设计模式。

### 禁止拼 HTML 字符串

不许 `innerHTML = "..."`、`insertAdjacentHTML`，也不许任何「模板字符串生成标记再塞进 DOM」的写法。节点用 `document.createElement`（Kotlin/JS 中优先用 kotlin-browser 的类型化 API）逐个构造并组装。

### DOM 用对象操作，字段持有引用

需要反复访问的节点一律存成字段，直接对字段调方法；不要用 `querySelector` 当组件内部的状态管理方式。`querySelector` 只允许用于「从外部挂载点找目标」这类不属于组件自身结构的场景。

### 更新局部、直接、明确，不设通用刷新机制

状态变化只改相关的那几个节点，用命名的领域 setter 表达（如 `setResult` / `setLoading`），而不是把整个 UI 当成 data 的函数重算。用标准 DOM API 直说：`textContent`、`setAttribute` / `removeAttribute`、`classList.add/remove/toggle`、`hidden`、`disabled`、`value`、`href` / `src` 赋值等。

禁止实现 `render()` / `rebuild()` / `rerender()` 这类通用刷新入口；禁止因为一个字段变化就重建整个子树；禁止用「替换子树」模拟响应式更新：

```ts
set data(value) { this.#data = value; this.render(); }        // 禁止
update(data) { this.replaceChildren(); this.render(data); }   // 禁止
```

### `replaceChildren()` 分级使用

它本身不是禁品，禁的是把它当整组件的通用 render 机制：

- 允许：确实需要整体更新的局部集合（一次性静态组装、整批新条目、固定的「图标 + 文本」组合）。
- 禁止：清空组件自己的根子树再重建。

变长列表能增量就增量：按数据长度增删条目、复用已有条目对象，只有条目语义整体失效时才整批替换。

### 内容入口：命名的领域 setter

组件不接受整份 data blob，也不提供通用 `render` / `apply` / `update` 入口。每个组件暴露一组领域 setter，一个方法只碰它负责的那部分节点：

- setter 只做 mutation；变长集合按新长度增删条目、复用已有对象。
- setter 只写自己持有的节点，因此在元素尚未连接、甚至尚未插入文档时调用也安全。
- 不做 attribute reflection：不把 setter 的值镜像回 attribute。
- 新增字段就加对应 setter，不要回头引入 `setData()` / `update()`。

**例外（attribute 种子）**：由构建期插件生成、没有挂载点可调 setter 的元素，可在 `connectedCallback()` 里从 attribute 读一次作初始种子；这与「读取用于初始化」不冲突，仍属保留模式。手写挂载的元素仍走 setter。

### 生命周期：构造时建树

- 静态结构优先在 `constructor()` 中创建并组装完毕，`connectedCallback()` 只做必要的一次性初始化，不要把 `connectedCallback() → rebuild() → build()` 当标准生命周期。
- Custom Elements 规范限制：构造函数里不得给 `this` 加属性或子节点（`this.append(...)`、`this.setAttribute(...)` 都不行）；`attachShadow()` 合法，所以结构挂进 shadow root，light DOM 保持为空。
- 监听器按归属决定挂在哪：挂在自有节点上的写在构造函数里，无需清理；挂在 `document` / `window` / `matchMedia` 等外部对象上的，必须在 `disconnectedCallback()` 里移除，注册用幂等标志（元素移动或框架重挂载会再次触发 `connectedCallback()`）。

### 组件用 class，但不建通用组件基类

一个组件一个类，自带字段、构造时组装、自己的 setter；不做 `create()` / `apply()` 之类的模板方法抽象，那会把状态驱动刷新重新引进来。非元素的小部件（折叠控件、卡片等）同样是 class；函数式导出只留给真正的纯工具。

### 图标一律用官方 `<iconify-icon>`

- 不要自己封装 SVG（不手写路径、不拼 `data:image/svg+xml`、不做 CSS mask 助手）。
- 数据契约里图标就是 Iconify 名字字符串（如 `lucide:arrow-right`）。
- 尺寸/颜色用 CSS 作用在 `iconify-icon` 元素上，字形自带 `currentColor`。
- 尺寸只认 `font-size`：组件内部是 `<svg width="1em" height="1em">`，给宿主设 `width` / `height` 只会撑大空盒子。

### 样式默认私有，外提要有理由

样式先落在它自己身上：能用一条普通声明表达的写内联，内联表达不了的（`:hover`、`::before`、`@media`）写成这个组件自己的小段 CSS。不要顺手提取共享样式。全都共享，共享就不再共享：每段样式都允许多个组件依赖，改动影响面就无法判断；反过来全是私有，真正共享的那份也找不出来。私有样式一旦长在共享文件里，就只敢加不敢改。共享本身是一份承诺（reset、主题 token、父容器布局），改它等于同时改所有组件，说不清这份承诺就不该共享。

### 默认 Shadow DOM

- 组件默认渲染进 `shadow root`（`mode: 'open'`），样式通过 `adoptedStyleSheets` 或 shadow 内样式注入，避免与宿主页面互相污染。
- 主题靠 CSS 自定义属性继承穿过 shadow 边界；这些变量必须声明在文档的 `:root` / `[data-theme]` 上。组件内部不要写 `[data-theme]` 选择器，也不要依赖宿主 class。
- 只有继承属性穿得过边界：`box-sizing` 不是继承属性，shadow 内必须在自己的作用域重新声明 `box-sizing` 重置，不要依赖宿主的 `* { box-sizing: border-box }`。
- 万不得已才退回 light DOM（仅当必须直接复用宿主的 CSS 规则时），类名加项目前缀，新增例外要在评审里说明依赖了宿主的哪条规则。混合形态（部分 shadow、部分 light）要划清边界并记录原因。

### 无 document 环境安全

- 可能被 Node（SSR、`jsNodeTest`）加载的模块，类字段初始化器不要碰 `document` / `window` / `customElements`；这些入口要么带守卫，要么由调用方在浏览器环境触达。
- `CSSStyleSheet` 等浏览器对象必须惰性创建（在构造函数里），不要在模块级初始化。
- 浏览器专用的重依赖用动态 `import()` 按需加载，业务纯数据模块不要反向依赖重依赖。

### React 19 自定义元素

- 对象 prop 不会在 SSR/hydration 阶段设到自定义元素上，挂载用 callback ref 显式喂内容。
- `mount*()` 助手必须是纯 setter 调用（幂等）：StrictMode 双调用、元素移动后重挂载会重复喂同样的数据，重复执行必须无副作用。
- 预渲染 HTML 里自定义元素是空壳是已知取舍；light DOM 恒为空可以顺带消除 hydration mismatch。若控制台出现 hydration 报错指向自定义元素，说明有代码把节点挂回了 light DOM，修原因而不是用 `suppressHydrationWarning` 掩盖。

## 库产物的 DCE

Kotlin/JS 的 library 链接默认开 IR DCE，入口只有该模块自己的 `@JsExport`。wrapper 模块通常一个都没有，
于是 `.mjs` 会被削成一百多字节，消费方按文件 import 时拿到 `undefined`（`... is not a function`、
`Cannot read properties of undefined`）。

所以在 JS target 上统一加 `freeCompilerArgs.add("-Xir-dce=false")`：库不能假设自己一定被打进最终
bundle，而消费方打包时本来就会摇树，保留 public API 没有额外风险。

判断信号：`build/compileSync/js/main/productionLibrary/kotlin/<模块>.mjs` 只有一百多字节，而源码里有
非 external 的实现代码。注意 executable 消费方不受影响——依赖 klib 的代码会被打进它的单文件 bundle。
## 版本约定

每个子模块独立版本，格式为 `{上游 npm 版本}-kt.{修订号}`。上游 npm 版本只在根目录 `package.json` 的 `dependencies` 中声明；每个模块的修订号在根目录 `wrapper-revisions.properties` 中维护。根 `build.gradle.kts` 解析这两份数据，分别放入 `extra["npmVersions"]` 与 `extra["wrapperRevisions"]`，各子模块读取后声明 `npm(...)` 并推导版本。禁止在模块脚本里硬编码 npm 版本或 `kt.N`。

- 只发布带 `-kt.N` 后缀的版本，不存在不带后缀的版本。
- **工作树里的版本一律再带 `-SNAPSHOT`**：推导出的 `X-kt.N` 是「下一个要发的版本」，Central 上还没有，
  所以开发构建不冒用这个名字（本地发布也不会遮蔽真实版本，消费方能一眼分辨）。`-Pktjs.release=true`
  去掉后缀，`release.yml` 的两处 Gradle 调用都带着它；本地要发真版本时自己加。
- 每个模块的修订号独立递增，永不重置为 `kt.1`。它表示该模块的第 N 次 wrapper 发布，与上游 npm 版本各自独立演进。
- wrapper 代码或该模块的已发布元数据变化时，只把 `wrapper-revisions.properties` 中对应模块的修订号加一；其他模块保持原版本，发布时命令里不列它们，因此不会为它们产生新版本、新文件。Release Count 按 deployment 计，不受模块数影响，见「发布额度与产物瘦身」。
- 仅上游 npm 版本变化、wrapper 代码没变时，修订号保持不变；Dependabot 改 `package.json` 后，受影响模块的基础版本自动跟随（如 `3.0.4-kt.3` → `3.0.5-kt.3`），该模块作为新版本发布。
- 模块间的 `api(project(...))` 会解析到依赖模块当前的版本。一次提交同时变更多个模块时，必须在同一条发布命令里上传所有缺失版本；不要分多次只发布其中一个，否则 POM 可能指向尚未上传的依赖版本。
- 新增发布模块时，在 `wrapper-revisions.properties` 里从 `1` 开始加一行；缺少条目会在配置阶段直接失败。
- 消费方不必为了上游补丁等 wrapper 发版：在根构建脚本里用 `NpmExtension.override(...)` 覆盖 klib 记录的 npm 版本即可（根 `overrides` 对 workspace 内所有包生效）。不要用第二个 `npm(...)` 声明去改版本：它只改声明它的模块的 `package.json`，其他模块仍固定 wrapper 的版本，npm 可能装出两份。
- `override` 已在仓库内实测：把 `iconify-icon` 3.0.4 → 3.0.3、`@iconify/utils` 3.1.7 → 3.1.6 后，icon/utils 的浏览器测试与 tools 的 Node 测试全部通过，webpack 打包的也是覆盖后的版本。**改完 override 必须重建锁文件**：Gradle 用的是 npm 11，`overrides` 变化不会让旧锁失效，`npm install` 会认为 `up to date` 并继续装旧版本。可靠做法是删掉 `kotlin-js-store/package-lock.json` 后跑 `./gradlew kotlinNpmInstall`，再用 `./gradlew kotlinUpgradePackageLock` 把新锁写回。
- `-kt.N` 在 SemVer 中是预发布标识，优先级低于同基础版本的无后缀版本；因为永不发布无后缀版本，发布序列内部不会冲突。

## 仓库与本地镜像

仓库里提交的构建配置只使用官方源：`settings.gradle.kts` 用 Gradle Plugin Portal 与 Maven Central，`gradle/wrapper/gradle-wrapper.properties` 用 `services.gradle.org`。这样 GitHub Actions 和任何克隆仓库的人行为一致。

国内加速只在本机生效，通过 `~/.gradle/init.d/aliyun-mirror.gradle` 注入阿里云镜像，不提交到仓库；不要在 `settings.gradle.kts` 或 wrapper 配置里写镜像地址。用 Groovy 而不是 `.gradle.kts`：IDEA 同步时会对 `init.d` 下的 Kotlin DSL 脚本做独立编译，`beforeSettings` 等隐式接收者解析不了，会报一堆 `Unresolved reference`（命令行构建却正常）。

`kotlin-wrappers` 同步滞后，且有时只有 POM 没有 klib，而 Gradle 一旦在某个仓库找到元数据就不会回退到下一个仓库。`settings.gradle.kts` 因此用 `exclusiveContent` 把 `org.jetbrains.kotlin-wrappers` 和 `kotlin-js-plain-objects` 固定到 Maven Central；新增 wrapper 依赖时如遇 `Could not find ... .klib`，把对应 group/module 加进去。

## CI 与依赖更新

- `.github/workflows/ci.yml` 只在**所有 PR** 和手动触发时运行 `./gradlew build`（JDK 21，Ubuntu），
  **不再被 push 到 `master` 触发**：能进 `master` 的提交已经在 PR 上跑过同一套构建，再跑一遍只是重复
  消耗机器。需要验证 `master` 现状时用 `gh workflow run ci.yml`。
- `.github/workflows/dependabot-auto-merge.yml` 在 CI 成功后自动 squash 合并 Dependabot 的 PR。它用 `workflow_run` 而不是直接由 Dependabot PR 触发，因为后者拿到的 `GITHUB_TOKEN` 只读。CI 不再由 master push 触发不影响它：`workflow_run` 本来就只收到 PR 上的运行。
- `.github/dependabot.yml` 覆盖 `gradle`、`npm`（根目录 `package.json`）和 `github-actions` 三个生态。npm 版本由 Dependabot 改 `package.json`，Gradle 自动读取，不再手工改 `npm(...)`。
- Gradle wrapper 固定在 `9.4.1`，并在 Dependabot 里忽略 `gradle-wrapper`：IntelliJ IDEA 2026.2.3 同步 Gradle 9.8.x 项目时会报 `ExternalSystemPartialResolutionException`（消息为空，界面只显示“同步失败”），回退到 9.4.1 即恢复正常。等 IDEA 修复后再删除这条 ignore 并升级。
- Dependabot 的 npm PR 不会带 Gradle 生成的锁文件更新，所以 CI 对 Dependabot PR 先跑 `kotlinUpgradePackageLock` 再构建，并把校验过的锁文件作为 `npm-lock` artifact 上传；自动合并 job 下载该 artifact、提交到 PR 分支，然后 squash 合并。普通 PR 仍然严格校验锁文件。
- `kotlin-js-store` 里只有 Gradle 生成的锁文件，没有也不应该有 `package.json`；根目录的 `package.json` 才是版本清单，不要给 `kotlin-js-store` 配置 npm 生态的 Dependabot。
- 本地增量构建后，`jsPackageJson` / `rootPackageJson` 可能残留旧输出（模块版本变成 `0.0.0-unspecified`、漏掉 `packages_imported/*`），此时 CI 会报 `Lock file was changed`。执行 `./gradlew kotlinUpgradePackageLock --rerun-tasks` 重新生成锁文件并提交。
- 提升 `wrapper-revisions.properties` 的修订号也会改生成的 workspace 包版本，必须同时跑 `./gradlew kotlinUpgradePackageLock` 并提交 `kotlin-js-store/package-lock.json`，否则 CI 在 `:kotlinStorePackageLock` 报 `Lock file was changed`。

## 发布到 Maven Central

发布配置统一在根 `build.gradle.kts` 的 `subprojects {}` 里，使用
`com.vanniktech.maven.publish`，所以 group、POM、签名和 Central Portal 目标不会被各模块改乱。
group 固定为 `io.github.shijianjs`（GitHub 命名空间，Central 可自动验证）；`subprojects` 的
group 必须单独设置，根项目的 `group` 不会自动继承。

一次性准备：

1. 在 [Central Portal](https://central.sonatype.com/) 注册账号，添加并验证 `io.github.shijianjs`
   namespace（选择 GitHub 验证，用户名 `shijianjs`）。
2. 生成 GPG 密钥并把公钥发布到 `keys.openpgp.org` / `keyserver.ubuntu.com`。当前发布密钥指纹
   为 `BE2F 2272 947D 5C0D 119A F7FE 5F86 E41B 23AE 8164`（ed25519，2029-10-19 到期），
   公钥见 `https://keys.openpgp.org/vks/v1/by-fingerprint/BE2F2272947D5C0D119AF7FE5F86E41B23AE8164`。
3. 在 Central Portal 生成 **User Token**（不是登录密码）。
4. 本机发布需要 User Token 的两部分作为 `mavenCentralUsername` / `mavenCentralPassword`，以及
   `gpg --export-secret-keys --armor <key id>` 导出的私钥。私钥按插件文档处理：去掉第一行和
   最后两行、删除所有换行，放进 `signingInMemoryKey`；密钥有密码时设
   `signingInMemoryKeyPassword`，`signingInMemoryKeyId` 可选。下文的
   `ORG_GRADLE_PROJECT_` 前缀把环境变量映射成同名 Gradle 属性。
   （历史配置在 GitHub 仓库 Secrets：`MAVEN_CENTRAL_USERNAME`、`MAVEN_CENTRAL_PASSWORD`、
   `MAVEN_CENTRAL_SIGNING_KEY`、`MAVEN_CENTRAL_SIGNING_KEY_PASSWORD`，删除工作流后不再被读取。）

### 发布流程

发布是两段式，Central 只在第二段被触及：

1. 本仓库 `.github/workflows/release.yml`，只有 `workflow_dispatch`：
   解析版本 → 用仓库里的签名密钥签名 → 发布到模块内的 `build/hub-staging` 文件仓库 →
   `scripts/hub-release.py` 为**每个 Maven 坐标**打一个 `.tar.xz` 并生成注册 → 创建/更新
   GitHub Release 并上传归档 → 把注册推到 hub → 触发 hub 的 `upload=false` dry run 并等待它结束。
2. hub `shijianjs/maven-central-publishing` 手动 dispatch 且勾选 `upload=true`，才真正上传
   Central，并在成功后删除已满足的注册。

不在本仓库直接 `publishToMavenCentral` 的原因：一次 release 的多个模块要合并进 hub 的同一次
deployment，Release Count 才只算一次；归档也可以跨项目攒批。本仓库只负责产出签名好的构件、
归档和注册。

```bash
gh workflow run release.yml -f release=release-kt.5 \
  -f modules=ktjs-iconify-icon,ktjs-iconify-utils
```

- `release`：接受 `release-<数字>` 与 `release-kt.<数字>`（当前为 `release-kt.5`）。新发版优先用
  `release-kt.<N>`，与模块的 `-kt.N` 修订号对齐；历史 tag `release-1` / `release-2` 保持不变。
  tag 由工作流创建（指向触发时的提交），工作流不会移动已有 tag。
- `modules`：逗号分隔；留空表示四个模块全发。按上游发版节奏，只列本次修订号变化的模块。
- `register`（默认 true）：把注册推到 hub；关掉则只做构建和 GitHub Release。
- `verify`（默认 true）：触发 hub 的 dry run 并等待；关掉则到 Release 为止。

重跑同一 `release`：已存在的 Release 用 `gh release upload --clobber` 覆盖同名归档，注册按
sha256 覆盖旧文件。归档内的时间戳固定为 1980-01-01、条目顺序固定，但 Gradle 产出的
klib/jar/module 本身不是逐字节可复现的（ZIP 元数据会变），所以重跑会得到新的 sha256 并改写
注册。这是预期行为，覆盖是幂等的；不要把归档 sha256 当成构建输入的指纹。

版本仍完全由 `package.json` 与 `wrapper-revisions.properties` 推导，工作流不重复 `-kt.N` 规则：
`./gradlew -q printPublishedVersions` 输出 `模块=版本`，只把 `modules` 选中的模块传给
`hub-release.py`。未提升修订号的模块保持已发布版本，不要把它们列进来。

### 文件仓库与打包

`subprojects` 里给每个模块注册了名为 `hubStaging` 的 file repository
（`<module>/build/hub-staging`），任务名 `publishAllPublicationsToHubStagingRepository`。它与
`publishToMavenCentral` 共用同一套 vanniktech 配置：同样的 POM、空 javadoc、排除签名校验和、
同样的签名，只是不发网络请求。

`scripts/hub-release.py`：

- 一个 KMP 模块有两个 publication，因此两个坐标：`<module>` 和 `<module>-js`；
- 只保留 Central 需要的文件（pom、构件、sources、javadoc、`.module`、
  `kotlin-tooling-metadata.json` 及各自的 `.asc`），丢弃 `.md5` / `.sha1` 等校验和；
- 归档内是 Maven 仓库布局，且只含一个坐标；
- 注册写到 `build/hub-release/registry/shijianjs/ktjs-iconify/<artifact>.json`；
- 同时写 `hub-manifest.json`，供 release notes 与排查使用。

本地复现（签名密钥处理见上一节）：

```bash
./gradlew -q printPublishedVersions
ORG_GRADLE_PROJECT_signingInMemoryKey="$(< ~/central-signing-key.txt)" \
ORG_GRADLE_PROJECT_signingInMemoryKeyPassword=... \
./gradlew :ktjs-iconify-icon:publishAllPublicationsToHubStagingRepository \
          :ktjs-iconify-utils:publishAllPublicationsToHubStagingRepository
python3 scripts/hub-release.py --project shijianjs/ktjs-iconify --release release-2 \
  --module ktjs-iconify-icon=3.0.4-kt.4 --module ktjs-iconify-utils=3.1.7-kt.4 \
  --archives build/hub-release/archives --registrations build/hub-release
```

本地还可以用 hub 的脚本预检，不碰网络上传：在 `maven-central-publishing` 里执行
`python3 scripts/collect.py --local <本仓库>/build/hub-release` 再 `python3 scripts/stage.py`
（`stage.py` 会探测 `repo1`）。

hub 的 `jreleaser.yml` 对每个 `*-js` 坐标显式设了 `jar: false`、并关掉 `verifyPom`：KMP 的 JS
publication 是 `<packaging>klib</packaging>` + `.klib`，Central 接受，但 JReleaser 的 PomChecker
不认这个 packaging，且它把除 pom/aar/war/zip 以外的 packaging 都当成必须有同名 `.jar`。
`jar: false` 只能按 `groupId` + `artifactId` 精确匹配，所以**新增 KMP 模块（产生新的 `*-js`
坐标）时，必须先在 hub 的 `artifactOverrides` 里补一条**，否则 hub 整批失败。

### hub 凭据与注册提交

`GITHUB_TOKEN` 只对**本仓库**有效，写不了 hub。跨仓库动作使用本仓库 Secret
`HUB_RELEASE_TOKEN`：

- fine-grained PAT，只授权 `shijianjs/maven-central-publishing`；
- 权限：Contents **Read and write**（推注册）、Actions **Read and write**（dispatch 并读取 hub
  运行）；Metadata 只读由 GitHub 自动附带。

工作流直接 push 到 hub 的 `main`，不经过 PR：

- hub 的 `main` 没有分支保护，注册是「一个项目 + 模块一个文件、新版本覆盖旧文件」的小改动；
- hub 没有 PR CI 可以给 auto-merge 当门禁；为它再加「注册校验 + 自动合并」只会多一个工作流，
  而且创建 PR 仍然需要同一个 PAT；
- 注册内容先由 `hub-release.py` 按 hub 的规则校验（POM 存在、每个文件有非空 `.asc`、单个坐标），
  hub 侧 `collect.py` / `stage.py` 又完整重验一遍，推错了会被 hub 的运行挡住。

push 带 rebase 重试：hub 的 upload job 成功后也会推同一分支删除注册，两者可能撞车。`verify`
步骤 dispatch `hub.yml`（`upload=false`）并等它结束：这一步跑 hub 的 collect → stage →
`jreleaser deploy --dry-run`，会下载归档、校验 sha256、检查签名、探测 `repo1` 剪枝并产出
bundle，但不访问 Central。

hub 侧真正上传前还需要在 hub 仓库配置 `MAVEN_CENTRAL_USERNAME` / `MAVEN_CENTRAL_PASSWORD`
（Central User Token 的两半）以及 `maven-central` environment；本仓库不再保存 Central 凭据。
签名密钥 `MAVEN_CENTRAL_SIGNING_KEY` / `MAVEN_CENTRAL_SIGNING_KEY_PASSWORD` 仍在本仓库，供
`release.yml` 签名使用。

### 发布额度与产物瘦身

Central 社区版按组织限制每月的 Release Count、File Count 与 Release Size。三者的计量口径不同：

- **Release Count 按 deployment 计**，不按模块或坐标计。vanniktech 的 `MavenCentralBuildService`
  是 Gradle 共享服务（`maxParallelUsages = 1`），在构建结束时把本次构建里注册的所有 publication
  压成一个 zip、上传为一个 deployment。一次 Gradle 调用里放多少模块、多少版本都只算一次。
  Central 上的部署名可以印证：单坐标是 `group-artifact-version`，同 group+version 的多坐标是
  `group-version`，版本不一致时是 `group-<timestamp>`（如
  `io.github.shijianjs-1792580173977`，一次含 types/tools/utils）。
- **File Count 与 Release Size 按实际上传的构件累计**，所以只发变更模块、精简每个构件才有意义。

由此得到的硬规则：

- **所有待发布构件必须进入同一次上传**：把所有变更模块的 `publishToMavenCentral` 任务写在同一条
  Gradle 命令里，不要按模块循环调用，那会把 1 次 deployment 拆成 N 次 Release Count。跨项目
  汇总发布同理：多个项目的构件要先合并成一个 bundle，再上传一次。
- **只发变更模块**：修订号按模块维护，未变更模块的版本已经在 Central 上，发布命令里不要列出它们。
  这减少的是 File Count、Release Size 和无意义的版本号，不是 Release Count；不要为了省额度把
  四个模块一起加一。
- **javadoc 空包**：`configureBasedOnAppliedPlugins(javadocJar = JavadocJar.Empty())`。Central
  要求 javadoc 文件存在，但 Dokka HTML 的静态资源会在每个模块里重复约 1.1 MB；API 文档由
  `pagesSite` 统一部署到 GitHub Pages，不在构件里重复。
- **不传签名校验文件**：显式调用 `excludeSignatureChecksums()`，保证不会为 `.asc` 上传
  `.md5` / `.sha1`。Central 不校验这些文件，它们只占 File Count；vanniktech 0.37 的默认值
  已经是排除，显式声明用于防止默认值变化（KTC-5453、gradle/gradle#20232）。

Release Count 的真正杠杆是「把一次上传攒大」：额度紧张时把多个模块的变更集中到一个固定发版时间，
在同一条 Gradle 命令里一次发布。

### 跨项目汇总发布

汇总仓库是 `shijianjs/maven-central-publishing`，只做「下载 → 校验 → 剪枝 → 合并 → 上传」，
不编译任何项目。上传用 [JReleaser](https://jreleaser.org/) 的
`deploy.maven.mavenCentral`，不要手写 Publisher API：官方文档明确说该 API 面向「实现发布
客户端」的工具作者，自己发布应用现成客户端。JReleaser 内部是一套独立的 Publisher API SDK
（`jreleaser-mavencentral-java-sdk`），负责打包、上传、状态轮询、错误解析和重复坐标检查。

发布**没有定时任务**，只能手动触发。默认 `upload=false` 只执行 `jreleaser deploy --dry-run`
产出 bundle；勾选 `upload` 才真正上传，随后删除本次已满足的注册。

项目侧交付物是一条注册和一个归档：

- 注册是 `registry/<owner>/<repo>/<module>.json`，包含项目、模块、版本、release 编号、归档链接
  与 sha256。一个项目 + 模块一个文件，新版本**覆盖**旧文件而不是追加；字段与完整示例见 hub 的
  `registry/README.md`。
- 归档里只能有一个模块的一个版本，使用 Maven 仓库布局 `group/artifact/version/`，包含 pom、
  构件、sources、javadoc 和每个文件的 `.asc`。推荐 `.tar.xz`（solid 压缩对重复内容更友好），
  也接受 `.zip` / `.tar.gz`。

产出归档而不上传的方式（本仓库已由 `release.yml` + `hub-release.py` 实现）：

- Gradle 项目：`maven-publish` 往 `build/staging-repo` 这类 file repository 发布，再
  `tar -C build/staging-repo -cJf <module>-<version>.tar.xz .`。vanniktech 没有「只打包不上传」
  的开关。
- Maven 项目：`central-publishing-maven-plugin` 的 `skipUpload=true` 会生成
  `central-bundle.zip` 而不上传，是官方支持的产出方式。

上传归档到 GitHub Release 后计算 sha256，提交注册。hub 会探测 `repo1` 上的 POM，已发布坐标整组
剔除；JReleaser 上传前还会对每个 POM 调 `isPublished`，发现已存在直接失败，它是最后一道防线。
构件已由项目侧签名，hub 保持 `sign: false`。上传失败时不要 drop（保留给 Sonatype Support），
让 job 失败、注册保持不动即可；hub 已有 `concurrency`，不会并行上传。

每个组织每月只消耗「发版次数」个 Release Count，与项目数、模块数无关。项目侧已经自动化到
「触发 `release.yml` 即可产出归档和注册」；真正上传仍是 hub 的一次手动 dispatch。

本地检查发布内容时，`publishToMavenLocal` 对非 `-SNAPSHOT` 版本也强制签名，需要提供
`signingInMemoryKey` 等属性。只想看 POM 和构件清单时，可以临时把模块版本改成 `-SNAPSHOT`，
或者只运行 `generatePomFileForKotlinMultiplatformPublication`、`buildKotlinToolingMetadata`。

### klibs.io 自动发现

klibs.io 没有需要提交的元数据文件，它从 Maven Central 和 GitHub 自动抓取，满足以下条件即可被收录：

- 项目开源且托管在 GitHub。
- 至少一个构件发布到 Maven Central，且确切版本已同步到 Google 的 Maven Central 镜像（同步有延迟）。
- 至少一个构件是 Kotlin Multiplatform 项目，并发布 `kotlin-tooling-metadata.json`。Kotlin
  Multiplatform 插件会自动生成该文件，`maven-publish` 会把它附到根 publication 上；当前四个
  模块虽然只有 JS target，也属于 KMP 并满足此条件。
- POM 的 `url` 或 `scm.url` 是有效的 GitHub 仓库链接。根 `build.gradle.kts` 已统一设置，
  改仓库地址时要同步修改，否则 klibs.io 无法关联源码。

发布后可以在 `https://klibs.io/package/{GROUP_ID}/{ARTIFACT_ID}/{VERSION}/status` 查看索引状态，
例如 `https://klibs.io/package/io.github.shijianjs/ktjs-iconify-utils/3.1.7-kt.1/status`。镜像同步
完成后仍未被发现，可以在
[klibs-io-issue-management](https://github.com/JetBrains/klibs-io-issue-management/issues/new?template=index_request.yml)
提交 index request。

## 演示页面与 GitHub Pages

- 站点分三块，全部由 `./gradlew pagesSite` 组装进 `build/pages`：**文档在根目录**、演示在 `demo/`、API 文档
  在 `api/`。`pages.yml` 只有 `workflow_dispatch`，不随 push 自动部署；Settings → Pages 的 Source 必须选
  **GitHub Actions**。
- 站点地址为 `https://shijianjs.github.io/ktjs-iconify/`，演示在 `/demo/`，API 文档在 `/api/`；README、
  模块 README 与 `Config.kt` 的导航都把这两个地址写成完整 URL（写成 `/demo/` 这类站内路径会被
  `onBrokenLinks = throw` 判成死链，因为那不是本 Docusaurus 构建的路由）。
- **docs 模块**（`:docs`）是 Docusaurus 站点，配置在 Kotlin 里：`docs/src/jsMain/kotlin/…/Config.kt`（导航、
  i18n、侧栏、prism、mermaid）、`ClientModule.kt`（route 变化后装 kit 元素与右侧目录折叠）、
  `resources/{css,pages,docs,static,i18n}`。文案与页面都放在 `resources` 下，构建产物在
  `build/js/docusaurus/docs/build`。
- 首页一律用 **ktjs-docusaurus-kit** 的组件（`<ktjs-hero>` / `<ktjs-features>` / `<ktjs-next-steps>` /
  `<ktjs-action>` / `<ktjs-badge>`），不要手搓等价版式；这些元素在各自 shadow root 里，用普通 CSS 选择器
  在文档页面上找不到它们，验收要连 shadow 一起看。
- 每页中英成对：英文在 `resources/docs/`，中文在 `resources/i18n/zh-Hans/docusaurus-plugin-content-docs/current/`
  的同名相对路径；`Config.kt` 的 `sidebars()` 列的是这些 doc id，漏一边就是 404。
- **`startArguments = listOf("--locale", "zh-Hans")`**：`./gradlew :docs:docusaurusStart` 默认起中文站；开发
  另一个语言时用 `--locale en`。
- 图用 mermaid 围栏块（` ```mermaid `），不要贴图片：主题在 `themes` 里注册了 `@docusaurus/theme-mermaid`，
  亮暗切换会跟着变。`themeConfig.mermaid.theme` 用的是 mermaid 自家的 `redux-color` / `redux-dark-color`，
  它认不出的值会被静默忽略，只能在浏览器里核对。
- 本地预览：`./gradlew pagesSite` 后给 `build/pages` 起静态服务器；站点挂在 `/ktjs-iconify/` 前缀下，直接开
  `file://` 会因相对路径与 CORS 打不开。
- **demo 用 `ktjs-demo-kit` 的外壳**：`index.html` 只剩一个 `<ktjs-demo-layout id="demo">` 加两条 Lumo 样式
  链接，页面、导航、语言与主题切换、面包屑、版本号都在 kit 里；`demo` 只留内容：

  ```text
  demo/src/jsMain/kotlin/io/github/shijianjs/ktjs/iconify/demo/
  ├── Main.kt          挂载外壳：菜单 DemoMenu + 文案 SiteTexts + 版本 / 三个站点链接
  ├── SiteMenu.kt      SiteMenu.menu（分组与图标）、VERSION 与三个 URL 常量
  ├── SiteTexts.kt     中英文案
  └── page/
      ├── gallery/     GalleryPage.kt          # 概览：八张图标卡
      ├── element/     TransformationsPage.kt  # rotate / flip / inline
      ├── element/     ModesPage.kt            # svg / bg / mask
      ├── utils/       UtilsPage.kt            # 本地注册 + iconToSVG / getIconCSS
      └── loader/      LoaderPage.kt           # 按名字 loadIcon
  ```

  四条路由 + 概览，分组是 `start` / `element` / `utils`；**每页一个 `DemoPage` 子类**，只做
  `page.setTitle/setSummary`、往 `page.body` 加区块，翻译走 `Translations` + `Binder`（切换语言时
  由外壳调 `applyTranslation`，页面不能自己重建）。
- demo 的两个构建期拷贝任务：`copyLumoStyles` 从 npm workspace 的
  `node_modules/@vaadin/vaadin-lumo-styles/dist` 拷 `lumo.css` / `utility.css`（kit 外壳用 Vaadin 组件，
  缺 Lumo 变量会裸样式），`brandAssets` 从 `docs/src/jsMain/resources/static/img` 拷 logo 进 `img/`——
  两处都挂在 `jsProcessResources` 上。`compilerOptions.target = "es2020"`：Vaadin 25 的组件包是 ES2022
  起点，目标不能留默认的 ES5。
- demo 的端到端测试是 `demo` 的 JVM 目标里的 Playwright JUnit 5 套件
  （`demo/src/jvmTest/kotlin/demo/e2e`）：Playwright 驱动打包后的
  `demo/build/dist/js/productionExecutable`，`DemoServer` 用 Hutool 的 `SimpleServer` 在测试 JVM 内
  提供静态文件，不涉及 `build/pages` 与 API 文档。运行 `./gradlew :demo:e2eTest`；它不在 `check` 里，
  CI 在 `pagesSite` 之后单独执行。`jvmTest` 本身被禁用，避免 `build` / `check` 依赖浏览器。Playwright
  与 Chromium 复用 `:ktjs-iconify-icon:kotlinInstallPlaywrightBrowsers`，因此
  `com.microsoft.playwright:playwright` 的版本必须与 KGP 安装的 npm `playwright` 一致（当前都是
  1.61.0），升级 KGP 后若浏览器版本不匹配，重新跑安装任务。
- 断言写法跟外壳走：页面内容在 `ktjs-demo-page` 自己的 shadow tree 里，`document.querySelectorAll`
  恒为空——「每个 icon 都渲染完」这类判断要穿透两层 shadow（`ktjs-demo-layout` → `ktjs-demo-page`）
  并且要求 `length > 0`，否则空数组的 `every` 恒真、等不到渲染就判过。路由靠点菜单项
  （`#demo vaadin-side-nav-item[data-route='modes']`），语言靠 `[data-menu='lang']` +
  `[data-action='lang:zh-Hans']`。`vaadin-text-field` 不是 `<input>`，不要用 `fill()`，用
  `evaluate("(el, value) => { el.value = value }")`；它的 `label` 是属性，文本节点不会显示。
- Dokka 2.2.0 同时应用到根项目和四个 wrapper 子模块；聚合入口是根项目的
  `dependencies { dokka(project(...)) }`，任务为 `dokkaGeneratePublicationHtml`（2.x 已移除旧的
  `dokkaHtmlMultiModule`）。
- 文档站构建的两个坑：① `mavenLocal()` 里 POM-only 的 `kotlin-stdlib` 会让 `:docs:compileKotlinJs` 在每个文件上
  报 `Missing stdlib class`，`settings.gradle.kts` 因此用 `exclusiveContent` 把 `org.jetbrains.kotlin` 钉到
  Central；② 根 `package.json` 缺 `browserslist` 时 Babel 没有目标、async/await 降级，mermaid 的
  `__DOCUSAURUS_MERMAID_LAYOUT_ELK_ENABLED__` 守卫不再被摇掉，构建会去找没装的
  `@mermaid-js/layout-elk` 而失败。

## 文档约定

- 需要跨会话、跨上下文感知的信息（环境约定、构建方式、模块结构、容易踩的坑）记录在本文件。
- 只与某个目录强相关、篇幅较长的说明，放在该目录下的 `AGENTS.md`（如 `ktjs-iconify-tools/AGENTS.md`），根文件只保留指向它的简短索引。
- 跨项目需要感知的信息也记录在本文件：本仓库会作为模板创建更多 wrapper 项目，约定应写成不依赖具体模块名的通用规则，而不是只活在当前模块或当前对话里。
- **能画就画**：结构、依赖方向、数据流向、调用时序、状态机能用 mermaid 说清的一定画图，不要只堆段落和表格；
  图与正文同语言，图里不写实现细节。表格留给并列取值与选项对照。
- 公开声明都要有 KDoc：上游源码或 README 有说明的，翻译并改写过来；没有的按实际行为补充。描述以源码为准，不要照搬过时或错误的理解。
