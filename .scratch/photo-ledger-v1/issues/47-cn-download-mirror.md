# 票 47：国内下载入口（免翻墙）

- Owner: agent（QoderCN）
- Created: 2026-11-30
- Status: Resolved

## 背景 / 动机

GitHub 在国内需翻墙，普通用户（不会翻墙）无法从 Release 页下载 APK；
应用内「检查更新」也只跳 GitHub 原站。需要一个免费、无需服务器/账号的
国内可达下载通道，覆盖「已装旧版的用户更新」与「README 新用户下载」两条路径。

## 方案

1. `update/UpdateChecker.kt`
   - 解析 Release `assets`，取第一个 `.apk` 直链（`pickApkAsset`）
   - `Accelerate`：`gh-proxy.com` / `ghfast.top` 节点前缀 + 原始 GitHub 地址
   - API 直连失败时经 `gh-proxy.com` 转发**同一只读请求**兜底（隐私口径不变：
     仍无任何用户数据，仅应用 UA）
2. `ui/UpdateDialog.kt`：发现新版本弹窗三入口——国内加速（推荐）/
   国内加速·备用线路 / GitHub 原站；安装仍是浏览器 + 系统安装器，
   签名校验兜底（同一签名才能覆盖安装）
3. README：新增「下载」区（国内加速 + GitHub 原站）、功能与隐私口径同步；
   ADR-0003 追加修订（联网白名单的镜像转发说明）

## 可用性探测（2026-11-30，WSL，`curl -r 0-0`）

| 节点 | APK 资产 | GitHub API | Release 页 |
|---|---|---|---|
| gh-proxy.com | 206 | 200（真 JSON） | 200 |
| ghfast.top | 206 | 403 | 302（不代理页面） |
| ghproxy.net | 206 | 500 | 302 |
| github.moeyy.xyz / gh.llkk.cc | 不可达 | 不可达 | 不可达 |

结论：主线路 gh-proxy.com（API 兜底也靠它），备用 ghfast.top（仅下载）。

## 验收

- 单测：`pickApkAsset`（选 apk / 忽略非 apk / 大小写 / 空列表）、
  `accelerate` 拼接、`isNewer` 回归
- 编译：`:app:testDebugUnitTest` 通过（Windows 侧 Gradle）
- 真机：以 release 签名覆盖安装测试版（versionName `0.5.4-test` / code 38，
  触发 Available 态），账目数据完好（11 月 62 笔），弹窗三入口渲染正常，
  用户实测「没问题」

## Resolved

- 结论（2026-11-30）：落地。`UpdateChecker` 解析 APK 资产并生成国内加速直链，
  API 直连失败经 gh-proxy.com 转发兜底；更新弹窗三入口（国内加速 / 备用线路 /
  GitHub 原站）。单测 10/10 通过（`:app:testDebugUnitTest`，Windows 侧 Gradle）；
  真机侧 TCP 443 连通 gh-proxy.com、ghfast.top 均成功。
- 真机结论（2026-11-30）：release 签名打测试版（code 38 / `0.5.4-test`）覆盖
  安装，同签名升级数据无损；手动检查弹出「发现新版本 v0.5.5」三入口弹窗，
  用户实测通过。注意测试版 code 38 > 线上 0.5.5 的 37，后续版本号需 ≥38。
- 后续可选：若想要更"正规"的国内落地页，可建 Gitee 镜像仓库（需作者账号 +
  实名，每个 Release 手工上传 APK）；公益节点方案零维护，先沿用。
