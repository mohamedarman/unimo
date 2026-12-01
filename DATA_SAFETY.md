# Data Safety Form Answers - Unified Cloud File Manager

## Declaration

This app collects and processes the following data types. All data handling is described in the associated Privacy Policy and Terms of Service.

## 1. Data Types

### 1.1 Required for Core Functionality

| Data Type | Category | Usage | Protection |
|---|---|---|---|
| OAuth 2.0 Access Token | Credentials | Authenticate Drive API calls | Keystore-backed encrypted storage; excluded from backup |
| OAuth 2.0 Refresh Token | Credentials | Obtain new access tokens when access token expires | Keystore-backed encrypted storage; excluded from backup |
| Account Email | Identifier | Identify connected Google Account | Visible in UI; excluded from logs/analytics |
| Account Display Name | Identifier | Display account identity in UI | Visible in UI; excluded from logs/analytics |

### 1.2 Optional / User-Contributed

| Data Type | Category | Usage | Protection |
|---|---|---|---|
| Account Display Label (user-set) | Optional | User-set label for account distinction | Stored locally; user-clearable |
| App Settings (theme, grid density) | Optional | User preferences | Stored locally; user-clearable |
| Search History | Optional | Recent queries, user-clearable | Stored locally; user-clearable |
| Recently Accessed Files | Optional | LRU cache of FileRefs | Stored locally; user-clearable |
| Favorite Files | Optional | Starred FileRefs per account | Stored locally; user-clearable |
| Audit Events | Optional | Record of disconnect/delete actions | Stored locally; bounded retention; user-clearable |

### 1.3 Not Collected (N/A)

| Data Type | Reason |
|---|---|
| File contents / file bytes | App is a management layer; bytes stay in Google Drive |
| Search query text | Not stored beyond current session |
| Account passwords | OAuth-only authentication; no password flow |
| Precise location | Not required for Drive functionality |
| Phone contacts | Not relevant to app function |
| Device ID/hardware identifiers | Not collected |
| Crash reports with PII | Debug logs compiled out of release builds (LG-5) |

## 2. Data Usage

### 2.1 First-Party Use
- OAuth tokens: Authenticate all Drive API calls
- Account metadata: Scope file operations to correct account
- App settings: Persist user preferences across sessions
- Cached file metadata: Display file listings without re-fetching
- Search history: Suggest refinements in search UI
- Favorite files: Show star status in file lists
- Audit events: Track disconnect/delete actions for user awareness

### 2.2 Third-Party Use
- **None**. No data is shared with third-party SDKs or analytics providers.
- Google Drive API: Data is sent directly from device to Google, not through our servers.

### 2.4 Data Brokers / Advertising
- **None**. The app contains no advertising SDKs, no data brokers, and no third-party analytics.

## 3. Data Security

### 3.1 Encryption At Rest
- OAuth tokens: Keystore-backed encrypted storage with AES-256 SIV
- Database: Room database file (SQLite) on device storage
- Preferences: EncryptedSharedPreferences with equivalent protection

### 3.2 Access Controls
- Only the Unified Cloud File Manager app can decrypt and read token material
- Android's platform security model enforces component isolation
- No exported components expose account data to other apps without user intent

### 3.3 Security Measures
- Tokens excluded from Android backup (prevents extraction via backup)
- Debug logging compiled out of release builds (LG-5, Rules.md §12)
- Automated log-scanning test prohibits token patterns in logs (LG-7, Rules.md §12)
- Prohibited-properties list redacts sensitive data from any logs that are written
- Keystore-backed key invalidation detected on lock-screen change (ST-6, Rules.md §10)
- Disconnect is complete: revoke + delete tokens + purge metadata + purge thumbnails + stop workers + drop document-provider roots (ST-4, Rules.md §10)

## 4. Data Retention

### 4.1 Token Retention
- Tokens persist until the user disconnects the account or clears app data
- Access tokens are short-lived; refresh tokens are used to obtain new access tokens
- On disconnect, tokens are revoked at Google and deleted from Keystore

### 4.2 Cached Metadata Retention
- File metadata cached until evicted by TTL or user-clearable action
- On account disconnect, all cached metadata for that account is purged
- User can clear cache at any time from Settings

### 4.3 User-Clearable Data
All stored data is user-clearable from the app's Settings screen:
- Cache (with confirmation)
- Search history (with confirmation)
- Recent files list (with confirmation)
- Favorite files list (with confirmation)
- All connected accounts (with confirmation: revokes tokens and purges data)
- Audit events (with confirmation)

## 5. User Controls

### 5.1 In-App Controls
The following controls are available within the app:
- **Connect/Disconnect Google Account**: Add or remove authorized accounts
- **Re-authorize**: Re-authenticate a disconnected or expired account
- **Clear Cache**: Remove cached metadata and thumbnails
- **Clear Search History**: Remove recent search queries
- **Clear All Data**: Remove all local data (tokens, cache, history, favorites, audit events, all accounts)

### 5.2 Platform Controls
- **Android Settings → Apps → Unified Cloud Manager → Storage → Clear cache**: Removes cached files
- **Android Settings → Apps → Unified Cloud Manager → Storage → Clear data**: Removes all app data (equivalent to "Clear All Data" in-app)
- **Google Account Manager**: Revoke app access from Google's security page

### 5.3 Data Export / Transfer
The app does not provide data export functionality, as all file content remains in Google Accounts. The user can export their Google Drive data via Google Takeout independently.

## 5. Safety Section

### 4.1 What This App Accesses

| Permission | Type | Justification |
|---|---|---|
| OAuth 2.0 Scopes | `drive.readonly` (primary) / `drive` (if write features enabled) | Browse, search, download, and/or upload files in Google Drive |
| Account Management | Connect/disconnect Google Accounts | Core app functionality |
| Storage Access | Read device storage (via SAF) | File picker for upload destinations |
| Account Basic Profile | Read DISPLAY_NAME, EMAIL | Account identification in UI |

### 4.2 What This App Does NOT Access

| Data Type | Justification |
|---|---|
| Phone contacts | Not relevant to Drive functionality |
| Precise location | Not required for Drive browsing |
| SMS messages | Not relevant to app function |
| Call logs | Not relevant to app function |
| Camera | Only if user initiates file upload from device |
| Microphone | Not used |

### 4.3 Privacy and Security Practices

- **Permission justifications**: Every scope has a plain-language explanation at request time and in settings (UX-06, PRD.md §13.1)
- **Minimal permissions**: Only scopes justified per feature; no speculative scopes (SEC-08, Rules.md TK-5)
- **Sensitive data handling**: Filenames treated as sensitive and excluded from telemetry (LG-3, SEC-10, Rules.md §12)
- **No background scraping**: Background metadata refresh is opt-in and disclosed (IDX-04, PRD.md §9.5)
- **No polling**: Debounce instead of polling for updates (QD-5, Rules.md §33.3)
- **Rate limit respect**: Exact provider quotas are adjustable per project and visible in Cloud Console (Q-06, Rules.md §33.5.6)

---
*This Data Safety form answers file is designed to match the actual data the Unified Cloud File Manager app collects, how it is used, and the security measures in place. All claims match the app's documented behavior and architecture.*