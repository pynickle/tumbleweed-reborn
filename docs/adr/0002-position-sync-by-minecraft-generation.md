# Position sync diverges by Minecraft generation

To avoid vanilla entity delta-position drift (MC-170907) on rolling **Tumbleweeds**, `1.21.1` keeps a `ServerEntity` mixin paired with a `CustomPacketPayload` anchor sync packet, while `26.1.2`, `26.2`, and `26.4` drop both and call vanilla's `Entity.setRequiresPrecisePosition(true)` instead.

## Considered Options

- **Port `ServerEntityMixin` + custom anchor payload to `26.x`**: Rejected because `ServerEntity` internals changed across every `26.x` release (`26.1.2` -> `26.2` -> `26.4`), creating fragile mixin maintenance and custom networking boilerplate that vanilla's built-in precise position flag completely eliminates.
- **Accept vanilla `VecDeltaCodec` drift on `1.21.1`**: Rejected because slow-moving, continuously bouncing entities accumulate visible client/server desync without quantized anchor sync.

## Consequences

- `26.x` branches carry zero custom network payloads and zero `ServerEntity` mixins.
- `26.x` sends full double-precision position sync packets at the 30-tick update interval instead of relative deltas, which is negligible given the low per-player entity cap (default 8).
