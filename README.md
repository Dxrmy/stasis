<div align="center">

<img width="100%" src="docs/banner.png" alt="Stasis Banner">

<p><b>Stasis</b> is a client-side Fabric optimizer that puts idle mod hooks into stasis and caches per-reload lookups, cutting per-frame and per-tick overhead with zero visual changes.</p>

<p>
  <img src="https://img.shields.io/badge/Minecraft-26.3-4CAF50?style=for-the-badge&logo=minecraft&logoColor=white" alt="Minecraft 26.3" />
  <img src="https://img.shields.io/badge/Fabric-0.16+-2196F3?style=for-the-badge" alt="Fabric 0.16+" />
  <img src="https://img.shields.io/badge/Client--Side-Only-00BCD4?style=for-the-badge" alt="Client-Side Only" />
</p>

</div>

---

<div align="center">
  <h2>What It Does</h2>
  <p>
    <b>Zoomify Idle Fast-Path</b>: short-circuits <code>Zoomify.getZoomDivisor()</code> to <code>1.0</code> whenever neither the primary nor secondary zoom is active, skipping the full divisor calculation every frame.<br>
    <b>PolyCompose Frame Skips</b>: cancels <code>HostEvents.postFrameStart()</code> and <code>postFrameEnd()</code> while no GUI screen is open, removing per-frame Compose overlay work outside menus.<br>
    <b>Punchy Per-Reload Cache</b>: caches <code>PunchyTuningConfig.getActiveMixPackOptionIds()</code> and <code>getMixPackSlotOptionIds(slot)</code> for the lifetime of a <code>ResourceManager</code>, eliminating repeated resource-pack iteration and string normalization across Punchy's state machines.<br>
    <b>Dependency-Gated Mixins</b>: every optimization only applies when its target mod is loaded, so Stasis is a no-op on setups without Zoomify, PolyCompose, or Punchy.
  </p>
</div>

---

<div align="center">
  <h2>Quick Install</h2>
  <p>
    Requires <b>Minecraft 26.3</b> and <b>Fabric Loader (&gt;= 0.16.0)</b>.<br>
    <i>(Optional: <b>Zoomify</b>, <b>PolyCompose</b>, or <b>Punchy</b> &mdash; each feature activates only when its mod is present.)</i><br><br>
    Download <code>stasis-1.1.0.jar</code> from <a href="https://github.com/Dxrmy/stasis/releases">Releases</a> and drop it into <code>.minecraft/mods/</code>.
  </p>
</div>

---

<details>
<summary><strong>Technical Details &amp; Building from Source</strong></summary>

- <code>StasisMixinPlugin.shouldApplyMixin()</code> gates <code>ZoomifyMixin</code> on <code>zoomify</code>, <code>HostEventsMixin</code> on <code>polycompose</code>, and <code>PunchyTuningConfigMixin</code> on <code>punchy</code>.
- Punchy caches are keyed by the active <code>ResourceManager</code> instance and cleared on <code>PunchyTuningConfig.loadAndApply(...)</code> at both <code>HEAD</code> and <code>RETURN</code>, so stale entries never survive a resource-pack reload.
- Targets <b>JDK 21</b> (<code>compatibilityLevel: JAVA_21</code>). No Gradle wrapper is committed; compile against the Minecraft <code>26.3</code> client jar, <code>fabric-loader</code>, and Mixin, then package <code>src/main/resources</code> plus the compiled classes into a jar.

</details>
