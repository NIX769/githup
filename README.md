# githup-miuix

Android 上的第三方 GitHub 客户端，约 350 KB：**WebView 跑一套纯前端单页应用，原生层只干 Web 干不了的事** —— 绕过跨域的网络请求、系统文件选择器、二进制上传、下载后拉起安装器。所以体积很小，仓库浏览、Issue / PR、Actions、Release、上传文件这些都跑得动。

本仓库是 [Buwrt/githup](https://github.com/Buwrt/githup) 的**二改版**：功能与实现沿用原项目，界面整体换成了 **MIUIX（HyperOS 设计语言）** 风格 —— 纯色画布、白卡圆角、主色 `#3482ff`、MiSans 字重、统一缓动，并在「设置 → 外观」里提供深色模式、六色强调色、三档圆角、底栏样式、动效与代码字号。包名改为 `com.hubmobile.app.nix7`，与原包可共存安装。

**觉得好用的话，点个 Star 呗 ⭐** —— 这是我自己在用的包，星星多了更有动力接着改。

## 能干什么

- **看代码**：文件树、README 渲染、代码高亮（浅色 / 深色两套主题）
- **盯动态**：通知列表、未读角标、一键全部标已读；首页活动时间线
- **Review**：Issue / PR 列表与详情、评论、diff 高亮、合并状态
- **查 CI**：Actions 运行与日志，构建产物直接下载、解压、安装
- **发版**：创建 Release、上传附件，也能让 Actions 云端帮你打包 APK
- **搜索**：仓库 / 用户检索，粘贴 GitHub 链接直接跳到对应页面；Trending 按日 / 周 / 月与语言筛选

其余功能（写操作、翻译本页、平板横屏、两步验证器等）与原项目一致，改动记录见 [CHANGELOG.md](CHANGELOG.md)。

## 安装要求

- Android **7.0**（API 24）及以上，`targetSdk 34`
- 首次安装未知来源 APK 时，系统会要求授权「允许来自此来源的应用」
- 用到的权限：`INTERNET`、`ACCESS_NETWORK_STATE`、`VIBRATE`、`READ_MEDIA_*`（上传文件）、`REQUEST_INSTALL_PACKAGES`（下载 APK 后直装）

## 截图

`preview/` 下放了 50 张真实截图，覆盖登录、首页、仓库、Issue、PR、Actions、Release、搜索、个人主页、设置、深色模式等界面。

## 下载安装

最新版在 [Releases](https://github.com/NIX769/githup-miuix/releases) 里，下载 `githup-v1.2.21.apk` 直接安装；同包名升级覆盖安装即可，不用先卸载。

| 项 | 值 |
|---|---|
| 文件名 | `githup-v1.2.21.apk` |
| 大小 | 930,996 字节（约 0.9 MB） |
| SHA-256 | `9a67d0951055e9199860bb50c839c4eb2e2dd2b7a41a09d60dfa302f53189547` |
| 版本 | versionName `1.2.21` / versionCode `1002021` |
| 包名 | `com.hubmobile.app.nix7` |
| 最低系统 | Android 7.0（API 24） |

> 核对 SHA-256 可以确认下载没被掉包，它与 [version.json](version.json) 里的 `sha256` 是同一个值。
> App 内「设置 → 检查更新」也会自己比对一次，已是最新版时完全静默。

## 声明

**本项目是 [Buwrt/githup](https://github.com/Buwrt/githup) 的二次修改版（二改）**：界面、包名与仓库标识在原项目基础上做了改动，其余功能与实现沿用原项目。原作者的贡献归原作者所有，本二改版与原作者无隶属关系；有问题请提到本仓库的 [Issues](https://github.com/NIX769/githup-miuix/issues)。

**关于你的 Token 与个人信息**：登录用的 Personal Access Token **只保存在你自己的设备上**（系统 Keystore 加密的本地存储），仅用于调用 GitHub 官方 API —— 不上传、不同步、不经过任何第三方服务器，也不写进日志或崩溃报告。本仓库没有任何统计、埋点或上报代码：**我对你的个人信息不感兴趣**，能看到它的只有 GitHub 和你自己的手机。

- 本应用是个人学习目的的第三方客户端，与 GitHub, Inc. 没有隶属关系。所有数据通过 GitHub 官方公开 REST API 获得。
- 图标：[GitHub Octicons](https://github.com/primer/octicons)（MIT）
- 代码高亮：[highlight.js](https://github.com/highlightjs/highlight.js)（BSD-3-Clause）
- Markdown：[marked](https://github.com/markedjs/marked)（MIT）
- HTML 净化：[DOMPurify](https://github.com/cure53/DOMPurify)（Apache-2.0 / MPL-2.0）
