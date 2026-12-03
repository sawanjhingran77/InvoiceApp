# Invoice AI Manager — Android Studio project

Java / Android / Room / CameraX-ready architecture / ML Kit OCR / Google Drive REST / XLSX export.

## What is included
- Room SQLite database with invoice, item, invoice-item mapping and sync metadata.
- ML Kit on-device text recognition for invoice images.
- Basic rule-based invoice parser and an editable verification step.
- Local item JPEG compression (1280 px long edge, JPEG quality 78).
- Local search assistant that retrieves actual SQLite records.
- XLSX export with Invoice Summary and Item Details sheets.
- Drive REST upload client, sync worker hook and manual/automatic sync entry points.
- Unit and instrumentation test examples.

## Build
1. Install Android Studio (current stable) and JDK 17.
2. Open this folder in Android Studio.
3. Allow Gradle to sync.
4. Set an Android SDK platform matching compileSdk 35.
5. Run on an Android 8.0+ device/emulator.
6. Grant camera permission when prompted if adding live CameraX capture; current MVP imports invoice images through Android's document picker.

## Important configuration before release
This is an implementation starter, not a production-certified release. Google Drive upload requires OAuth setup:
- Create a Google Cloud project.
- Enable Google Drive API.
- Configure Android OAuth client for the exact application ID and signing SHA-1/SHA-256.
- Use Google Identity Services AuthorizationClient with `https://www.googleapis.com/auth/drive.file`.
- Request/refresh access tokens at runtime and pass the short-lived token to `DriveApiClient`.
- Never hard-code client secrets or store access tokens in source code.
- Persist Drive folder IDs and file IDs in sync_records; use update semantics for an existing file to avoid duplicates.

## AI hybrid mode
The included `AiSearchAgent` is the deterministic local retrieval layer. For cloud AI:
1. Retrieve candidate invoice/item rows locally.
2. Send only the minimum retrieved fields to your chosen LLM endpoint over HTTPS.
3. Ask the model to answer strictly from supplied records and return invoice IDs as evidence.
4. Display the original retrieved rows alongside the generated explanation.
5. Keep a local-only mode when offline. Do not send invoice images or personal data without explicit user consent.

## OCR hybrid mode
ML Kit text recognition runs on-device. The included parser handles common invoice number/date/GSTIN/total patterns; invoice formats vary, so user verification is mandatory. Add a cloud document-understanding adapter for complex layouts only after user consent.

## Storage and backup
App-private files are used under `files/InvoiceAI/`; Android removes them when the app is uninstalled. Export/backup or Drive sync is therefore important. For user-visible exports, add Android Storage Access Framework `ACTION_CREATE_DOCUMENT` and persist URI permissions.

## Known implementation boundaries
- This starter imports invoice images/PDF-rendered images; PDF page rendering and live CameraX capture are extension points.
- `SyncWorker` is a queue placeholder; the OAuth token lifecycle, folder discovery, resumable uploads, conflict resolution and database backup upload must be completed for production.
- Excel is generated locally; upload confirmation is present, but actual Drive upload is gated on OAuth integration.
- The item photo screen stores item metadata and compressed photos, but invoice-to-item linking UI should be added for full end-to-end workflows.
- Add encryption at rest, biometric app lock, audit logs, data retention controls and robust migrations before storing sensitive business records at scale.
