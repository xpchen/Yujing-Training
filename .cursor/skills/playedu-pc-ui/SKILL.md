---
name: playedu-pc-ui
description: PlayEdu 学员端（playedu-pc）页面与组件规范。在开发或修改 playedu-pc 前端页面、路由、API 时遵循本规范，保持与现有首页、课程、最近学习等风格一致。
---

# PlayEdu 学员端 UI 规范

## 技术栈与目录

- **框架**: React 18 + Vite；路由 React Router；UI 组件 Ant Design；样式 SCSS Modules。
- **入口**: `src/main.tsx`；路由 `src/routes/index.tsx`；API `src/api/`（通过 `internal/httpClient` 发请求）；页面 `src/pages/`；公共组件 `src/compenents/`。
- **布局**: 带顶底栏的页面放在 `WithHeaderWithFooter` 下，使用 `<Outlet />` 渲染子路由；顶栏导航在 `compenents/header/index.tsx` 的 `navs` 数组中配置。

## 页面结构

- 每个功能页一个目录：`src/pages/<feature>/index.tsx` + `index.module.scss`。
- 设置 `document.title` 与页面含义一致（如「考试列表」「答题」）。
- 页面根节点使用 `main-body` 或与现有页一致的容器 class，内容区使用本页 `styles["content"]` 或类似，保持与「最近学习」等页的宽度（如 1200px）和留白一致。

## API 调用

- 新接口在 `src/api/` 下新增或扩展模块，使用 `import client from "./internal/httpClient"`，通过 `client.get(url, params)`、`client.post(url, body)` 调用。
- 接口路径与后端一致：如 `/api/v1/exam/list`、`/api/v1/exam/paper/index`。
- 在 `src/api/index.ts` 中导出新模块（如 `export * as exam from "./exam"`）。

## 路由与导航

- 需登录的页面放在 `PrivateRoute` 内，与首页、课程、最近学习同级。
- 在 `src/routes/index.tsx` 的 `WithHeaderWithFooter` 的 `children` 中增加 `path: "/exam"` 等路由；懒加载使用 `lazy(() => import("../pages/exam/..."))`。
- 在 `compenents/header/index.tsx` 的 `navs` 中增加一项：`{ key: "/exam", label: "考试" }`，与「首页」「最近学习」同级。

## 样式与组件

- 使用 SCSS Modules：`import styles from "./index.module.scss"`，类名用 `className={styles["content"]}`，避免全局类冲突。
- 列表、卡片、按钮等优先使用 Ant Design（Row/Col、Card、Button、Spin、Empty、Modal 等），与现有页面一致。
- 需要统一空状态时使用项目已有的 `Empty` 组件。

## 状态与请求

- 使用 `useState` 管理列表、loading、弹窗等；需要时使用 `useEffect` 在挂载时请求数据。
- 请求前 `setLoading(true)`，在 `then`/`catch` 中 `setLoading(false)`；列表为空且非 loading 时展示空状态。

## 命名与类型

- 接口返回的数据用 TypeScript 类型或 interface 描述（如 `ExamItem`、`PaperListItem`），便于维护和提示。
