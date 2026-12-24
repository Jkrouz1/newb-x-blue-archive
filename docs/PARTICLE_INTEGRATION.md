# Blue Archive firework particles

The resource pack includes four standalone Bedrock client-particle definitions:

- `ba:firework_dust`
- `ba:firework_spark`
- `ba:firework_puff`
- `ba:firework_bokeh`

The matching 64x64 RGBA textures live in `textures/particle/`.

These definitions can be invoked for testing with the Bedrock `/particle` command:

```mcfunction
/particle ba:firework_dust ~ ~1 ~
/particle ba:firework_spark ~ ~1 ~
/particle ba:firework_puff ~ ~1 ~
/particle ba:firework_bokeh ~ ~1 ~
```

**Important:** particle JSON files do not automatically replace or intercept vanilla firework rocket behavior. Automatic firework integration requires a compatible behavior-pack/entity event or script hook. This resource pack intentionally does not modify vanilla entities or behavior packs. These are optional, ready-to-wire effects.

The JSON structure follows the Bedrock particle-effect document format. Runtime loading still needs to be checked in the target Minecraft/MB Loader combination.
