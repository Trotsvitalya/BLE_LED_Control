# Local interoperability boundaries

The app controls only explicitly selected, owned/authorized lighting devices through local BLE. Discovery, saved groups and imported backups never authorize a device. Names and signal strength are not identity proofs; randomized addresses require fresh selection. Legacy BLE protocols generally do not authenticate ownership, and the local checkbox is not cryptographic device authentication.

Publication supports only five documented plaintext Govee profiles. Encryption metadata that is required, unknown or malformed stops the transaction; no cipher, pairing-secret query, proprietary credential, handshake or downgrade workaround is present. H1270 encrypted control and unqualified vendor/advanced protocols remain unsupported.

A successful write is transport submission, not physical execution. Android H6159 power/brightness/legacy RGB/raw-mode/firmware observations are separately parsed from checksummed device replies. Query echoes are rejected, and an ambiguous first OFF stays unknown. No white tint is converted into a claimed measured Kelvin value. EE20 and family-specific segment pages are not universally decoded. Only notifications received during the short authorized connection can update state; continuous disconnected button synchronization is unavailable. The refresh button performs read-only queries explicitly.

Jobs are serialized and bounded; no partially submitted control job is replayed. Query-only refreshes may reconnect within the bounded policy. State labels keep requested, pending, sent, unverified and failed commands separate from observed fields. Unknown firmware never grants new capabilities automatically.

Settings, RGB presets, groups and favorites remain app-private. Backups are explicit, bounded, versioned and validated before replacement. Backups intentionally include local device addresses, but cannot restore authorization or execute commands. Diagnostics use ephemeral aliases and redact unrecognized payload families. No automatic uploads or network permission exists. User-selected file providers may themselves synchronize files.

Questionable inherited crypto/catalog/table code is preserved privately and excluded from this publication. Publicly available or AI-assisted code is not automatically free of third-party obligations; no clean-room or definitive legal-clearance claim is made. Historical Git objects remain unchanged for transparency.
