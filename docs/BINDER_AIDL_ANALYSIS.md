# Binder and AIDL analysis workflow

The repository includes `tools/binder_aidl_scan.py` for scanning JADX output or extracted text files under `input/decompiled/`.

It records static clues:
- string literals passed to `ServiceManager.getService`, `checkService`, and `waitForService`;
- Java/Kotlin/AIDL interface declarations;
- interface descriptor string constants;
- numeric AIDL transaction constants.

Run locally or in CI:

```sh
python3 tools/binder_aidl_scan.py --input input/decompiled --output reports/binder-aidl-map.json
```

The scanner is intentionally conservative. It does not decompile APKs, prove that a service is registered, establish a valid Binder contract, or execute any service call. A string match is only a lead. Each candidate must be traced through the interface Stub/Proxy and then verified on the selected target ROM.

Proprietary APKs and decompiled source are not committed to this public repository. Place only material you are authorized to analyze in the local input directory or a private CI workflow.
