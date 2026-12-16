# Verified publication record

2026-12-16. Repository: [Trotsvitalya/BLE_LED_Control](https://github.com/Trotsvitalya/BLE_LED_Control); target branch: `main`. User explicitly authorized commits and pushes. The initial local and fetched remote baseline was `9a40c70`; the pre-push fetch confirmed no divergence. Normal pushes preserved remote history. No force-push, reset, tag or release was performed.

## Published implementation commits

| Commit | Result |
|---|---|
| [`d322df815a19196a5891e9002d5fee75d49470ea`](https://github.com/Trotsvitalya/BLE_LED_Control/commit/d322df815a19196a5891e9002d5fee75d49470ea) | Harden local BLE controls and publish reviewed plaintext protocol scope. Push accepted; `git ls-remote origin refs/heads/main` and GitHub commit API matched the exact hash. |
| [`2f11c2c6e8b0528d8b0e0a93184f2982637fb957`](https://github.com/Trotsvitalya/BLE_LED_Control/commit/2f11c2c6e8b0528d8b0e0a93184f2982637fb957) | Remove inherited protocol constant from historical notes. Expanded documentation guard was verified to reject the former index and pass the corrected tree. Normal follow-up push accepted; remote branch hash matched. |

This publication record and final validation metadata are committed afterward as a documentation-only follow-up. The delivery message records its exact hash after verifying the final remote branch. Existing public Git objects still contain historical excluded material; the changelog quote was removed from the current tree without rewriting older commits.

## Validation and CI status at recording

Published application source `2f11c2c6e8b0528d8b0e0a93184f2982637fb957` was rebuilt locally: `test assembleDebug assembleRelease lintDebug lintRelease --no-daemon --console=plain`, **BUILD SUCCESSFUL in 49s**, **21 JVM tests per variant**, **0 failures/errors/skips**, **5 lint warnings per variant**, **0 lint errors**. Both merged manifests and both packaged APK permission lists contain no Internet/network-state permissions. Excluded app crypto class is absent from both APK DEX contents. Final artifact sizes/SHA-256 are in [validation/RESULTS.json](validation/RESULTS.json).

[Initial published Android CI](https://github.com/Trotsvitalya/BLE_LED_Control/actions/runs/49924514379) completed **successfully** for `d322df8`, independently running the build/tests/lint/publication/merged-manifest gates on Linux.

- [Build Android APK](https://github.com/Trotsvitalya/BLE_LED_Control/actions/runs/49924838224): in_progress; conclusion: not yet available (source `2f11c2c`).
- [Build iOS IPA (iOS 15+)](https://github.com/Trotsvitalya/BLE_LED_Control/actions/runs/49924838377): queued; conclusion: not yet available (source `2f11c2c`).

Queued iOS jobs have not supplied Xcode evidence. No successful simulator/device build, physical BLE verification or continuous bidirectional-state certification is claimed. Workflow links are live and may finish after this record. Hardware/provenance/iOS verification remain release blockers; source publication does not promote compatibility.

## Publication scope

The staged source guard passed for 136 indexed files, staged whitespace review passed, six workflow/issue/project YAML files parsed, and local Markdown links resolved. Build output, temporary logs, diagnostic exports, private keys, decompiled APKs and private preservation copies are absent from the source commit. The five public plaintext profiles replace the excluded bulk/encrypted/advanced implementations. See [PUBLICATION_REVIEW.md](PUBLICATION_REVIEW.md) for all exclusions and preservation, [FINAL_REPORT.md](FINAL_REPORT.md) for behavior/limits and [LINT_REVIEW.md](LINT_REVIEW.md) for all 47 initial dispositions.
