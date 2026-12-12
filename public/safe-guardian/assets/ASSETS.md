# Asset Inventory & Field Dependencies — Safe Guardian

## 1. Embedded Visual Assets (`code_b35c5450.html`)
- **LOGO**: Embedded WebP logo for Safe Guardian header and brand badge (`data:image/webp;base64,...`), preserved at 100% original resolution without downsampling.
- **ROI**: Embedded JPEG badge for The ROI Architect™ (`data:image/jpeg;base64,...`), preserved intact.
- **CSI_LOGO**: Embedded WebP badge for C.S.I. Sportello al Cittadino (`data:image/webp;base64,...`), preserved intact.
- **PHOTO**: Embedded JPEG portrait for Giovanni Burdi (`data:image/jpeg;base64,...`), preserved intact.
- **TEASER_VIDEO**: Local path `uploads/gb-video-teaser-e0c695.mp4` with explicit missing-asset error card fallback when absent.

## 2. Master Contact Card
- Owner: Giovanni Burdi (`Web Developer · The ROI Architect™`)
- Phone: `+39 352 2101404`
- Email: `gianniburdi@gmail.com`
- Official Site: `https://gbhub-nu.vercel.app/`

## 3. Security & Key Folders
- **Local Key Folder (`.vault-keys/`)**: Holds localhost-only HMAC secret, device pairing certificate fingerprint, and offline vault signature verification key. Never exposed to the browser front-end.
- **Encrypted Patch Folders (`vault_patches/<repo>.enc.json`)**: Separate AES-256-GCM encrypted envelopes per repository (`Safe-Link`, `Aether-Console-Bridge`).
- **External Seeding Table (`seeding/dry_test_seed.json`)**: Isolated JSON table for dry tests and explicit Demo Mode; never bundled as active unlocked production state.
