# UI redesign: feature parity checklist

Source of truth: current Kotlin UI and MainActivity routes, checked against the connected Android App on 2026-12-04. This is a presentation redesign, not a feature reduction. The HTML is an isolated prototype: no access to the phone database, no real extraction, network requests, model downloads, APK installation, or destructive phone operations.

## Scope and corrections

- Preserve existing routes, actions, field validation, confirmation steps, image access, and navigation context.
- Remove the first prototype's invented manual-entry button. The current App uses screenshot import as the entry point.
- Correct backup copy: current backup is ZIP with entries, categories, photos and thumbnails; restore also accepts legacy JSON without photos. CSV is export-only.
- Keep screenshot thumbnails in the ledger and image preview in queue, draft confirmation and entry detail. Restyling must not remove image provenance.
- Phone checks are read-only navigation. No entries, categories, engine settings or files on the device are modified.

## Coverage

| Existing capability | Source | Redesigned location / prototype behavior |
| --- | --- | --- |
| Reverse chronological ledger, month grouping, monthly count/total | LedgerListScreen | Ledger, all-month view and month selector |
| Screenshot thumbnail; title falls back content -> merchant -> category | LedgerListScreen, EntryRowTexts | Ledger rows and detail |
| Search merchant/content/category/amount/date; result count and filtered totals | EntrySearch, MainActivity | Ledger search and grouped filtered totals |
| Empty ledger and no search matches | LedgerListScreen | No-match state; import empty-state preview |
| Gallery multi-select, external single/multiple image sharing | MainActivity.handleShareIntent | Import dialog; external Android sharing documented in entry instructions, not falsely emulated by HTML |
| Queue Pending/Processing/Done/Confirmed/Failed/Duplicate | ImportQueueScreen | Queue, labeled sample states; local file selection creates simulated queue items |
| Processing time, failure reason, duplicate notification, continue importing | ImportQueueScreen | Queue cards, elapsed/demo duration and continue-import action |
| One screenshot -> multiple drafts, per-draft confirmation, confirm all remaining | ImportQueueScreen | Multi-draft queue example; each draft has a direct-save 入账 button plus a separate 核对 / 编辑 form; confirm-all remains available |
| Fallback note and cloud input/output/total token usage | ImportQueueScreen, EntryEditScreen | Queue and details; only shown for cloud examples |
| Draft image comparison, low-confidence warning, editable fields, confirm/discard | DraftConfirmScreen | Draft modal; no draft silently saved on import |
| Edit merchant/content/actual paid/payment date/category; quick categories | EntryEditScreen, DateField | Entry detail with date picker and free-text category + quick choices |
| Delete confirmation; optional delete original screenshot | EntryEditScreen | Detail delete dialog, changes preview data only |
| Fullscreen image, zoom and pan | EntryEditScreen, ImportQueueScreen | Image viewer with zoom controls, wheel and pointer gestures |
| Category add/rename/delete, duplicate/empty validation | CategoryManageScreen | Category page and dialogs |
| Category reorder; fallback Other fixed last, not editable/deletable | CategoryManageScreen | Drag handle and accessible up/down controls; Other protected |
| Delete category moves entries to Other | CategoryManageScreen | Category delete confirmation and preview migration |
| Monthly total/count, month-over-month, average/max | SummaryScreen | Summary overview and stats |
| Historical queries and category/month detail | SummaryScreen | Month picker queries historical totals and category detail; redundant historical-month list removed with user approval. Category rows retain expansion and detail navigation context. Donut legend and category rows share color markers, amounts and percentages. |
| Preserve ledger and summary scroll when returning from detail | MainActivity | Detail dialogs leave underlying page/scroll intact |
| Model first-run guide, skip browsing, ready/start | ModelManageScreen | Model page, first-run scenario selector |
| RAM threshold, source selection, progress/cancel/retry/resume | ModelManageScreen | Model page, explicit simulated download state and low-RAM scenario |
| Local LiteRT model import, OCR model import and three-component status | ModelManageScreen | Model page local file controls; no actual model installation |
| OCR download/progress/cancel/retry | ModelManageScreen | OCR model section, simulated progress |
| Device/cloud selection and explicit first cloud consent | CloudSettingsScreen | Engine page and consent dialog; no real upload |
| HTTPS endpoint, model name, masked optional API key/show-hide | CloudSettingsScreen | Engine form; credentials only in page memory |
| Fast mode, connection test, fallback explanation | CloudSettingsScreen | Engine form; connection button explicitly validates locally, not a real service test |
| Backup counts, full ZIP export, ZIP/legacy JSON restore, replace warning | BackupScreen, BackupZip | Backup page and confirmation flow; ZIP generated locally from prototype fixtures; JSON/ZIP round-trip of this prototype supported |
| CSV with BOM and original columns including token usage | BackupCodec | Backup page, downloadable prototype CSV |
| Check updates; accelerated/backup/GitHub download choices | UpdateDialog | Update dialog with three labeled demo choices, no APK download |
| Developer tools: image/GGUF selection, OCR, inference, two E2E paths and result panels | SmokeScreen | Model -> developer tools; explicitly simulated outputs |
| System dark theme | Theme | Settings theme selector: system/light/dark |

## Limits

- HTML demonstrates existing actions and states; it does not replace Android runtime integrations.
- Shared images are selected using the browser file picker; Android share intents remain an Android integration requirement.
- Prototype backup files are deliberately marked with a separate format and must not be imported into the real App.
- Sample monthly baselines contain undisplayed entries. Monthly totals are labeled as examples; filtered totals and expanded rows cover only displayed examples.
- No Qoder session access is needed for this pass: current source plus the running App establish the feature inventory.

## Verification

- Connected-device navigation checked ledger, entry details, queue, categories, summary, backup, engine and model management. Left the device on the ledger; no saved phone data/configuration changed.
- Browser tested amount/date searches, category and historical month expansion, detail close preserving expanded state, per-draft and all-remaining confirmation, category add/rename/reorder/delete migration, entry deletion, invalid amounts, cloud consent, low-RAM guard and image zoom/reset.
- All nine page layouts checked for horizontal overflow at 320, 360, 390, 800 and 1440 CSS pixels. Light and dark views visually inspected.
- Actual in-browser ZIP round-trip preserved 15 sample entries, the November monthly total (263912 integer cents), count (52), and 15 photo files. Real App backup format is explicitly rejected by the prototype.
- UI audit: zero violations. Main/secondary text and action color contrast checked for light and dark surfaces. JavaScript syntax, unique HTML IDs and SVG references checked.
- Runtime integrations remain simulated: no OCR/LLM, network connection, model download, Android share-intent execution or APK update was run by the HTML.
