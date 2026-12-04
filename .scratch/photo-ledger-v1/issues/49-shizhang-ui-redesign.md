# 票49: 拾账 UI redesign

Type: task
Status: resolved
Owner: Codex
Resolved: 2026-12-04

## Scope

Implement the approved `docs/design/photo-ledger-redesign.html` in the Android Compose App, preserving the feature inventory in `docs/design/ui-feature-parity.md`.

- Real App icon + 拾账 branding; warm paper / pine green tokens and consistent typography, shapes and surfaces.
- Bottom navigation: ledger / summary / import queue / settings, with explicit import primary action.
- Ledger monthly overview, month selection, search and category filtering, screenshot thumbnails and existing detail navigation.
- Queue direct save remains one tap; separate review/edit path must preserve queue confirmation state, image, fallback date and token usage.
- Summary hierarchy and expandable detail, settings routes and all original management/download/backup/update/developer functions remain available.
- No prompt/grammar/schema or model-output contract changes. No database migration, no deletion of device data.

## Validation plan

Windows Gradle `:app:testDebugUnitTest` and APK build. Add tests for edited queue confirmation (date fallback, metadata and idempotence). Read-only connected-device UI checks after compatible install; never uninstall to work around signing mismatch.

## 结论

- 已按用户确认的 HTML 设计落地真实图标 + 拾账、主题、四项底部导航、月份联动、搜索筛选、队列直存 / 编辑、设置与管理页面。
- 用户后续确认移除汇总「历史各月」冗余列表，改由卡片切月；补齐饼图色点 / 类别 / 金额 / 占比图例，类别展开行及占比条同色。
- 新增队列编辑确认回归用例：截图 / token 元数据、空日期兜底、多单状态、重复点击幂等。
- Windows Gradle `:app:testDebugUnitTest :app:assembleRelease` 通过（107 tests，0 failures / errors）。真机同签名覆盖安装通过，原有 219 条账目保留；核对图标、月份联动、汇总及图例、设置和浅深色。
- 未改 prompt / grammar / schema，无数据库迁移；不需要端侧 30 图闸门。
- 发版：v0.6.0 / versionCode 41，同包名、同发布签名。真实云端提取、模型重新下载、备份覆盖恢复未为视觉验收重复执行。
