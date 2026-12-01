# Terms of Service - Unified Cloud File Manager

**Effective Date**: [Date of first release]
**Last Updated**: [Date]

## 1. Acceptance of Terms

By using the "Unified Cloud File Manager" app, you agree to these Terms of Service. If you do not agree to these terms, do not use the app.

## 2. Use License

### 2.1 Permitted Use
You may use the app for your personal, non-commercial purposes to:
- Browse files stored in your Google Drive accounts
- Upload files from your device to Google Drive
- Download files from Google Drive to your device
- Search across your connected Google Accounts
- Manage connected Google Accounts (add, re-authorize, disconnect)

### 2.2 Prohibited Use
You may not:
- Use the app to bypass Google Drive storage limits or quotas (N-03, N-15, Rules.md)
- Claim or imply that the app provides unlimited or additional Google Storage (N-01, N-16, Rules.md)
- Merge, pool, or combine Google Drive accounts into a single account (N-02, Rules.md)
- Reverse engineer, decompile, or disassemble the app
- Remove or bypass any security or authentication features
- Use the app for automated bulk file operations without user oversight
- Perform cross-account file moves or copies without explicit, separately-confirmed intent (N-05, Rules.md)

## 3. Account Responsibility

### 3.1 User-Account Relationship
- You are responsible for the Google Accounts you connect to the app.
- The app supports up to 5 connected Google Accounts (MA-01, Rules.md).
- You may disconnect any account at any time using the app's account management screen.

### 3.2 Authorization
- Connecting a Google Account requires your affirmative consent via Google's OAuth consent screen.
- The app requests only the scopes needed for each feature (SEC-08, Rules.md TK-5).
- You may revoke authorization at any time, which disconnects the account.

### 3.3 Security
- You are responsible for maintaining the security of your device.
- The app stores OAuth tokens using Android Keystore-backed encryption (ST-1, Rules.md §10).
- You should not share your device with untrusted individuals while the app is logged in.

## 4. Account Disconnection

### 4.1 User-Initiated Disconnection
When you disconnect an account via the app:
- The app revokes the OAuth grant at Google (best-effort)
- Local tokens are deleted from the device
- Cached metadata and thumbnails for that account are purged
- Background workers for that account are stopped
- The account's DocumentsProvider roots are removed

### 4.2 External Revocation
If you revoke the app's access from Google's "Security" page:
- The app will detect the revoked token on next operation
- The account status will change to "revoked" or "needs re-authorization"
- Cached data for the revoked account is marked as possibly-stale and non-actionable
- You can re-add the account at any time to re-authorize

## 5. Warranty Disclaimer

### 5.1 "AS IS" Basis
The app is provided "as is" without warranties of any kind, either express or implied, including but not limited to the implied warranties of merchantability and fitness for a particular purpose.

### 5.2 No Guarantee of uninterrupted access
Google Drive availability is outside our control. The app may occasionally be unable to connect to Google's services due to network issues, Google-side outages, or quota exhaustion.

### 5.3 No Warranty of Error-Free Operation
The app may contain bugs or errors. Users should expect some issues and should not rely on the app for critical file operations without verifying results.

## 6. Limitation of Liability

### 6.1 Maximum Liability
To the maximum extent permitted by applicable law, our entire liability arising out of or related to these Terms of Service or the app will not exceed $100.

### 6.2 Consequential Damages
You expressly waive any right to claim consequential, incidental, special, indirect, or exemplary damages, including loss of profits, goodwill, data, or other intangible losses, resulting from the use of or inability to use the app.

### 6.3 No Liability for Google Services
We are not liable for any changes to Google Drive services, Google API policies, or Google account restrictions that affect the app's functionality.

## 7. Termination

These Terms are effective until terminated. You may terminate them at any time by:
- Disconnecting all Google Accounts from the app
- Uninstalling the app from your device

We may also terminate these Terms if you breach any provision herein. Upon termination, you must cease all use of the app and destroy any copies of the app in your possession.

## 8. Governing Law

These Terms shall be governed by and construed in accordance with the laws of [Your Jurisdiction], without regard to its conflict of law provisions.

## 8. Dispute Resolution

Any dispute arising out of or relating to these Terms shall be resolved by binding arbitration in [Your Jurisdiction], under the rules of [Arbitration Institution]. The arbitrator's award shall be final and binding.

## 9. Contact

If you have questions about these Terms, contact us at [your-contact-email@example.com].