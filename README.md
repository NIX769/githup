# githup

Android 上的第三方 GitHub 客户端。名字里的 `hup` 是 **hub**，它是你装在口袋里的 GitHub。

技术实现上有点意思：**WebView 承载一套纯前端单页应用，原生层只干 Web 干不了的事** —— 网络请求绕过跨域、系统文件选择器、二进制上传、下载并拉起安装器。所以整套东西压缩到 **350 KB 上下**，却覆盖了浏览仓库、看 Issue / PR、查 Actions、发 Release、上传文件，甚至让 GitHub Actions 云端帮你打包 APK。

每个版本改了什么，记在 [CHANGELOG.md](CHANGELOG.md)（从 v1.1.3 开始）。

打开软件的瞬间，它会自动跟本仓库对比是不是最新版：**已是最新版时完全静默，一点反应都没有；有新版本才按版本号规则提醒。** 版本号不动也能发新版 —— 新包传上去、改一下校验值，用户在下次打开时就收到提示（比对的是安装包指纹，不只是版本号）。

---

## 🥧 路线图（先画个饼）

> 本 fork 的目标：**把 githup 的整套界面重写成 MIUIX（HyperOS 设计语言）风格。**

| 阶段 | 内容 | 状态 |
|---|---|---|
| P0 | Fork 仓库、立个牌坊 | ✅ 已完成 |
| P1 | 视觉层：MIUIX 大标题 + 卡片流布局、系统级圆角与阴影规范、浅色 / 深色双主题 | 🚧 计划中 |
| P2 | 动效层：列表回弹、页面转场、按压反馈全部对齐 HyperOS 手感 | 📋 排期中 |
| P3 | 组件层：按钮、开关、对话框、底部弹窗换成 MIUIX 组件库 | 📋 排期中 |
| P4 | 细节打磨：图标重绘、字体排印、深色模式逐页校对 | 📋 排期中 |

**饼是这么画的**：一个 350 KB 的 WebView 套壳，长出一副 HyperOS 原生应用的脸 —— 大标题随滚动收起、卡片之间呼吸感一致、动效有弹簧阻尼、深色模式不是反色而是重新调过的一套色板。体积不变，观感换代。

> 目前处于「先把饼画好」阶段，实现随后跟上。

> 本应用为个人学习用途的第三方客户端，与 GitHub, Inc. 无隶属关系。所有数据均通过 GitHub 官方公开 API 获取，访问令牌仅保存在你的设备本机。

| | |
|---|---|
| **下载** | [最新版 Releases](https://github.com/NIX769/githup/releases/latest) |
| **更新日志** | [CHANGELOG.md](CHANGELOG.md) —— 从 v1.1.3 开始，每个版本改了什么 |
| **反馈** | [Issues](https://github.com/NIX769/githup/issues) |

---

## 一句话了解它能干什么

| 场景 | githup 能做的 |
|---|---|
| 通勤路上要看代码 | 仓库文件树、README 渲染、代码高亮（浅色 / 深色两套高亮主题） |
| 有人 @ 我 | 通知列表、未读角标、一键全部标已读、批量操作 |
| Review PR | Issue / PR 列表筛选、详情、评论、合并状态、diff 高亮 |
| CI 挂了 | Actions 运行列表、日志、下载构建产物 ZIP 并自动解压出 APK 安装 |
| 发版本 | 创建 Release、上传附件（APK 等），或让 Actions 云端打包 APK |
| 摸鱼 | Trending 仓库榜，按日 / 周 / 月和语言筛选 |

---

## 功能一览

### 登录
- Personal Access Token 登录，页面里直接跳到带好权限的 Token 创建页，不用自己勾 scope
- Token 只存在设备本机（系统 Keystore 保护的 SharedPreferences），退出登录即从本机移除

### 首页 / 通知 / 探索 / 搜索
- **首页**：活动时间线、仓库快捷入口、"我的主页"
- **通知**：未读角标、全部标为已读、批量选择处理
- **探索**：Trending 仓库榜，可切换日 / 周 / 月，按编程语言过滤
- **搜索**：仓库、用户/组织的结果检索；**也可以直接粘贴一条 GitHub 链接**
  （`https://github.com/owner/repo`、`.../issues/123`、`.../releases/tag/v1.2.7` 等），
  会识别出目标并跳到 App 里对应的那一页；下载地址交给内置下载管理

### 个人主页
- 仓库 / Star / 关注者 / 正在关注 列表（带筛选与排序）
- 关注 / 取关、编辑个人资料、复制主页链接、在浏览器打开

### 仓库
- **关于区**：简介、Star / Watching / Fork、Releases、Packages、语言占比
- **代码浏览**：文件树逐级展开、README 自动渲染、代码高亮、图片预览、原始文件查看
- **Issue / PR**：打开/关闭筛选、标签、评论、创建与关闭
- **Actions**：工作流列表、单次运行详情、**构建产物直接下载并解压安装 APK**
- **Releases**：版本列表、资产下载
- **Commits / Contributors / Branches / Tags / Stargazers / Watchers / Forks**
- **仓库设置**：改简介、改可见性（公开 ⇄ 私有，带方向校准的二次确认）、归档 / 取消归档、删除仓库

### 写操作
- **新建仓库**：表单实时预览克隆地址，创建成功后弹出可复制的克隆链接
- **上传文件**：从设备任意目录选文件上传到仓库指定路径
- **创建 Release**：填版本号与说明，附带本地文件（APK 等）

### 云端打包 APK
- 「一键打包」向导：给任意 Android 仓库自动生成 `.github/workflows/build-apk.yml`
- **本机生成签名**：内置 `keytool` 的纯 Java 实现（`KeyTool.java`），口令 → keystore → Base64，**不需要电脑上装 JDK**
- 自动写入仓库 Secrets，触发工作流，构建完成后回到 App 下载产物并解压安装

### 设置
- 主题外观：跟随系统 / 浅色 / 深色
- 代码字号：12 / 13 / 15 / 17 px
- 启动页：默认打开哪个标签页
- API 配额：实时查看剩余次数与重置时间
- 清除缓存
- **检查更新**：手动检查是否有新版本

### 翻译本页（1.1.3 新增）

网页上的 GitHub 能用浏览器扩展翻译，App 里的 WebView 装不了扩展 —— 所以把翻译做进了 App 自己：

- 右上角地球图标是**总开关**，默认关。打开后当前页翻成中文，**换页继续翻**，关掉即还原原文
- **滚动驱动**：只翻屏幕上下各 600px 范围内的英文段，滚到哪译到哪，屏幕外的内容不翻
- 引擎挂了自动换下一个；某几段没翻出来会隔 4 秒自动重翻，最多 5 轮
- 自动跳过代码、仓库名、用户名、`@某人`、版本号这类不该翻的内容
- 译文缓存在本机，同一段不会重复请求

全部免费、开箱即用，不用注册不用 Key，默认**自动探测**谁最快：

| 引擎 | 特点 |
|---|---|
| 有道 | 国内直连最稳的免费引擎，无需 Key |
| 设备端翻译 | 系统内置，**离线、不联网、文本不出设备**；需装中英语言包 |
| DeepL | 质量最佳，公共 IP 偶尔限流 |
| Google | 老牌免费接口，需海外网络 |
| MyMemory | 兜底，全球可达，匿名有日配额 |
| ~~微软 Edge~~ | **已停用**：微软关闭了公开令牌接口（`edge.microsoft.com/translate/auth` 现返回 404），实现保留但已移出探测链 |

完整说明（怎么换引擎、为什么这么翻、踩过哪些坑）见 [docs/翻译本页.md](docs/翻译本页.md)。

### 平板 / 大屏（1.1.3 新增）

- 不再锁死竖屏：平板横持、分屏、折叠屏展开都跟随系统旋转，转屏不重建 Activity（登录态、翻译开关、滚动位置都不丢）
- 宽屏下内容限宽居中（900px），底部标签栏不再被拉成 1280px 平分
- 横屏时左右避开刘海 / 挖孔

---

## 安装要求

- Android **7.0**（API 24）及以上，`targetSdk 34`
- 首次安装未知来源 APK 时，系统会要求授权「允许来自此来源的应用」
- 用到的权限：`INTERNET`、`ACCESS_NETWORK_STATE`、`VIBRATE`、`READ_MEDIA_*`（上传文件）、`REQUEST_INSTALL_PACKAGES`（下载 APK 后直装）

## 截图

`preview/` 下放了 50 张真实截图，覆盖登录、首页、仓库、Issue、PR、Actions、Release、搜索、个人主页、设置、深色模式等界面。

## 下载安装

最新版在 [Releases](https://github.com/NIX769/githup/releases) 里，下载 `githup-1.2.8.apk` 直接安装即可（v1.2.8，918,226 字节）。

| 项 | 值 |
|---|---|
| 文件名 | `githup-1.2.8.apk` |
| 大小 | 918,226 字节（约 0.9 MB） |
| SHA-256 | `c4c75504ab5c157c7cefa21a396e6c5f7c002075a46f829000bc01e0518c75ee` |
| 版本 | versionName `1.2.8` / versionCode `1002008` |
| 包名 | `com.hubmobile.app.nix7` |
| 最低系统 | Android 7.0（API 24） |

> 下载后想确认没被掉包，可以核对上面的 SHA-256 —— 与
> [version.json](version.json) 里的 `sha256` 是同一个值。

> App 内「设置 → 检查更新」也能一键下载安装；打开软件时它会自己比对一次，
> 有新版本会提示，已是最新版则完全静默。

## 声明

本应用是个人学习目的的第三方客户端，与 GitHub, Inc. 没有隶属关系。所有数据都通过 GitHub 官方公开 REST API 获得，Token 只保存在你自己的设备上。

- 图标：[GitHub Octicons](https://github.com/primer/octicons)（MIT）
- 代码高亮：[highlight.js](https://github.com/highlightjs/highlight.js)（BSD-3-Clause）
- Markdown：[marked](https://github.com/markedjs/marked)（MIT）
- HTML 净化：[DOMPurify](https://github.com/cure53/DOMPurify)（Apache-2.0 / MPL-2.0）
