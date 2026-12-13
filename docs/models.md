# SML model files

SML (`services/SML`) needs OCR weights to start. They are **not committed** and **not baked into the Docker
image**: `.gitignore` blocks everything under `services/SML/models/` except the `.gitkeep` placeholders, and
`services/SML/.dockerignore` excludes `models/`.

## What is needed

| File | Size | Used for |
|---|---|---|
| `khmer_det_repvit_dbpp_latest.safetensors` | 12,741,264 bytes (~12 MB) | text detection (RepViT + DBNet++) |
| `khmer_rec_svtrv2_latest.safetensors` | 100,600,552 bytes (~96 MB) | text recognition (SVTRv2) |

Total: about 109 MB. SHA-256:

```
6720db50ed8756f1286653c8154493d0a5420c0d0636091645829fa80f0fbe11  khmer_det_repvit_dbpp_latest.safetensors
2aead8175ed67ce8492363ae8664963643f1dc2108b74c663ed224b2b648f41d  khmer_rec_svtrv2_latest.safetensors
```

`services/SML/models/scam/` is reserved for the scam model, which is not designed yet (empty).

## Where they come from

The weights belong to the `anaksor-ocr` package (pinned in `services/SML/requirements.txt`, version 0.1.4).
anaksor downloads them from the Hugging Face Hub repository **`Sokheng/anaksor-ocr`**, pinned to commit
**`7b88e650814bb93a7a1b78524f980631d5806df8`** (the folder name below is that commit).

Two ways to get them:

1. **Copy** them from a teammate's machine or the QA server (fastest, no network).
2. **Download once** with anaksor: in a local SML venv, set `OCR_ALLOW_DOWNLOAD=true` and
   `ANAKSOR_HOME=./models/ocr` in `~/.safemate/sml.config`, start SML once, then set
   `OCR_ALLOW_DOWNLOAD=false` again. With downloads off, SML refuses to start if the weights are missing.

## Where they go

```
services/SML/models/
└── ocr/
    └── 7b88e650814bb93a7a1b78524f980631d5806df8/
        ├── khmer_det_repvit_dbpp_latest.safetensors
        └── khmer_rec_svtrv2_latest.safetensors
```

- Local run (uvicorn in `services/SML`): `ANAKSOR_HOME=./models/ocr` (relative to `services/SML/`).
- Dev Docker (`deploy/compose.yml`): `../services/SML/models/ocr` is mounted read-only at `/models/ocr`.
- QA server (`deploy/qa/compose.yml`): weights live in `~/safemate/models/ocr` on the server
  (override with `SML_MODELS_DIR`), mounted read-only at `/models/ocr`.

Never commit weights. Keep the files `chmod 600` on the QA server (containers run as UID 1000).
