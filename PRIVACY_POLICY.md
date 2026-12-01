# Privacy Policy - Unified Cloud File Manager

**Effective Date**: [Date of first release]
**Last Updated**: [Date]

## 1. Introduction

This privacy policy explains how the "Unified Cloud File Manager" app ("we", "our", or "the app") handles user data. This app is a management and access layer for files stored in Google Drive. It does not store user file content on its own servers.

## 2. Information We Collect

### 2.1 OAuth Tokens
- **Access tokens** and **refresh tokens** are stored exclusively on the device using Android Keystore-backed encrypted shared preferences.
- Tokens are never transmitted to our servers, logged, or stored in any cloud database.
- Tokens are used solely for authenticating Drive API calls from the device.

### 2.2 Connected Account Information
- When a user connects a Google Account, we store minimal metadata:
  - Account email (display name only, not full profile)
  - Account display name (user-set label)
  - Connection status (connected, needs re-authorization, revoked, error)
  - Last successful synchronization timestamp
  - Granted OAuth scopes (as a JSON string, e.g., `["drive.readonly"]`)

### 2.3 App Settings and Preferences
- User preferences (theme, grid density, view settings) are stored locally on the device.
- Search history, recently accessed files, and favorite files are stored locally and are user-clearable.

### 2.4 What We DO NOT Collect
- **No file contents** or file bytes are ever stored on our servers or device database.
- **No search terms** are transmitted or stored beyond the local session.
- **No account passwords** are requested, entered, or stored.
- **No personally identifiable information** beyond the Google Account email (which the user provides during OAuth consent).
- **No analytics data** that contains file names, paths, or account emails.

## 3. How We Use Data

### 3.1 Local Operations
All data usage occurs locally on the device:
- Tokens are used to authorize Drive API calls.
- Account metadata is used to scope file operations to the correct account.
- App settings are used to persist user preferences across sessions.
- Cached file metadata is used to display file listings without re-fetching from Google Drive.

### 3.2 Account Isolation
Each connected account is fully isolated:
- Tokens, cached files, and operations for one account are never accessible from another account's context.
- The `accountId` field is present on every database row and cache key, ensuring strict isolation (Rules.md §12, I-1 through I-8).
- Disconnecting an account revokes its tokens, deletes its cached metadata, and removes its DocumentsProvider roots.

## 4. Data Storage and Retention

### 4.1 Token Storage
- **Platform**: Android Keystore-backed EncryptedSharedPreferences
- **Encryption**: AES-256 SIV for keys, AES-256 GCM for values
- **Backup**: Excluded from Android backup (ST-5, Rules.md §10)
- **Access**: Only the app can decrypt; the operating system cannot extract raw key material.

### 4.2 Database Storage
- **Room Database** stored in `context.getDatabasePath("unimo-database").getPath()`
- **Excluded from backup**: The database file is not included in Android automated backups.
- **Retention**: Data persists until the user clears it or disconnects the account.

### 4.3 User-Clearable Data
The user can clear the following from the app's Settings screen:
- Cache (thumbnail and metadata cache)
- Search history
- Recent files list
- Favorite files list
- Audit events (disconnect/delete records)
- All connected accounts (revokes tokens and removes data)

## 5. Data Sharing and Recipients

### 5.1 No Third-Party Sharing
- No file metadata, tokens, or user data is shared with third-party SDKs.
- No third-party analytics SDKs are integrated (Rules.md §13, TM-1).
- Firebase Analytics is not used (Rules.md §13, TM-5).

### 5.2 Required Sharing
- **Google Drive API**: File metadata and operations are sent directly to Google Drive via the Google Drive REST API. This is the intended function of the app.
- **Android DocumentsProvider**: When enabled, the app exposes connected-account file roots to the system file picker. This is a platform-level feature that the user explicitly enables.

## 6. User Rights

### 6.1 Disconnect Account
The user can disconnect any connected Google Account at any time. This results in:
- Immediate revocation of the OAuth grant at Google (best-effort)
- Deletion of all local tokens from Keystore
- Purge of that account's cached metadata and thumbnails
- Stopping of all background workers for that account
- Removal of the account's DocumentsProvider roots
- The account's files are removed from unified views but remain in the user's Google Drive

### 6.2 Clear All Local Data
The user can clear all local app data from Settings, which removes:
- All cached metadata
- All stored tokens
- Search history and recent files
- Favorite files and audit events
- All connected accounts

### 6.3 Export of Data
The app does not export user data to any external service, as all data remains stored in the user's Google Accounts.

## 7. Children's Privacy

The app is not directed to children under 13. It does not knowingly collect data from children. If a child connects a Google Account, the same privacy protections apply.

## 8. Changes to This Policy

We may update this privacy policy from time to time. We will notify users of significant changes by updating the "Last Updated" date and, if appropriate, sending a notification within the app. Users are encouraged to review this privacy policy periodically.

## 8. Contact

If you have questions about this privacy policy, contact us at [your-contact-email@example.com].

---
*This policy was generated to match the actual data collection and behavior of the Unified Cloud File Manager app. Files remain in the user's Google Accounts. The app adds no storage capacity.*