# CloudPro advanced features — status

## Real code added (pure logic + tests, UI wiring stepwise)
- Tags normalization + search across name/MIME/tags/extracted text
- Duplicate detection by content hash with wasted bytes
- Integrity status/report (missing remote, missing hash, trashed)
- Upload queue priority ordering, part-aligned resume offset, bandwidth delay
- Trash retention expiry, file version numbering
- Drive lock policy timing, temporary share expiry/revocation check
- OCR index entry + text search over extracted text

## Scaffold / design only (not fake UI)
- Encrypted local metadata: SQLCipher + Android Keystore wrapped key, copy-encrypt-verify-swap migration. Needs dependency + Room migration + device test; do not ship blind.
- Multiple Telegram profiles/accounts: `CloudProProfile` model; needs TDLib session isolation per profile.
- Temporary share links: expiry model only; real links need a relay/server or Telegram message forwarding design, read-only enforcement cannot be done by client alone.
- OCR: index/search model only; extraction needs ML Kit/Tesseract dependency + background indexing.

## APK signing / update channel
- Generate a release keystore offline, never commit it. Store base64 keystore + passwords in GitHub Actions secrets.
- CI: build signed APK on tag, publish to GitHub Releases (stable) and prerelease (beta).
- In-app update check should compare versionCode against the latest GitHub Release and link to it; verify APK signature before install prompt.

## Blocked here
- Gradle build/tests cannot run on this VM (plugin download via proxy fails, no Android SDK). Verify in GitHub Actions.
