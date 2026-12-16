# Published Govee plaintext protocol

Sources and licenses: [PROTOCOL_SOURCES.md](../PROTOCOL_SOURCES.md); runtime scope: [SUPPORTED_DEVICES.md](../SUPPORTED_DEVICES.md). These are interoperability facts, not a physical compatibility certificate.

- Service: `00010203-0405-0607-0809-0a0b0c0d1910`; write: suffix `2b11`; notify: suffix `2b10`. H6104 alone may use FFE0/FFE1 UART.
- Frames: exactly 20 bytes; byte 0 header, byte 1 command, bytes 2–18 payload/zero padding, byte 19 XOR of bytes 0–18. This family uses XOR, not a CRC. Overlong/invalid byte inputs are rejected.
- Power: `33 01 01` ON / `33 01 00` OFF, padded/checksummed.
- Brightness: `33 04 <raw>`; app percentage is clamped and rounded to the explicit profile scale (255 for legacy, 100 for documented common segmented profiles). Brightness zero is not silently treated as a power command.
- Legacy RGB: `33 05 02 R G B 00`; segmented common whole-strip RGB: `33 05 15 01 R G B 00 00 00 00 00 FF 7F`. The common mask is not generalized to every controller geometry.
- Android H6159 read-only queries: AA01 power, AA04 brightness, AA05 with selector 01 for mode, AA06 version. Exact frame length, XOR, header and payload semantics are checked. Query-equal replies are not confirmed state. OFF requires prior non-echo ON evidence in the same connection. Brightness zero/empty firmware are rejected. AA05 legacy RGB is accepted only with its color flag; white mode does not produce invented CCT.
- EE20, advanced segment pages, scene/music/video controls and temperature encoders are not exposed in this publication.
- BGC `2b12` is an encryption metadata probe. Only recognized explicit plaintext metadata permits continuation when present; encrypted, failed or unknown probe requirements stop. Encrypted advertising also stops before controls. No credential/secret read, handshake, cipher or authorization bypass is implemented.

Current transport prefers write-with-response when supported, otherwise uses no-response only when advertised. CCCD subscriptions complete before queries/writes; a failed subscription fails the readback transaction. A successful write is not command execution confirmation. Connections are short-lived and canceled on Android background/destruction/revocation.

Known complete public vectors are in [packet-vectors.json](packet-vectors.json); malformed/echo/boundary tests and fake callback tests are separate from physical verification.
