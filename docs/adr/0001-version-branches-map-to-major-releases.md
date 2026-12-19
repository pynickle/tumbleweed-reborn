# Version branches map sequentially to semver major releases

We maintain one dedicated Git branch per supported Minecraft version (`mc-1.21.1`, `mc-26.1.2`, `mc-26.2`, and `master` for `26.4`) rather than a single multi-version Stonecutter workspace, and port forward sequentially (`1.21.1` -> `26.1.2` -> `26.2` -> `26.4`) with a `BREAKING CHANGE: port to <mc>` commit at each step. This aligns directly with Better-Client's Architectury Loom toolchain (Gradle `8.14.8` / Java 21 on `1.21.1` vs Gradle `9.9.3` / Java 25 `loom-no-remap` on `26.x`) and lets `semantic-release` assign clean, non-overlapping major version lines (`1.x` for `1.21.1`, `2.x` for `26.1.2`, `3.x` for `26.2`, `4.x` for `26.4`).

## Considered Options

- **Stonecutter / single-branch multi-version build**: Rejected because Gradle 8 (`loom` remapped) and Gradle 9 (`loom-no-remap`) cannot share one wrapper cleanly, and `semantic-release` cannot maintain independent per-MC major release lines from a single branch.
- **Parallel branches created before initial release**: Rejected because `semantic-release` computes the next major version from ancestor Git tags; cutting later branches before the prior major tag exists would reset them to `1.0.0`.
