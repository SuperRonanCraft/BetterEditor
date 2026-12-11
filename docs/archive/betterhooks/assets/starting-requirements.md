# BetterHooks starting requirements

Recorded 2026-12-11 from the product discussion. These are accepted starting
constraints, not resolutions of investigation tickets. Later ticket resolutions
must explicitly identify any change to them.

## Product

BetterHooks sends supported Minecraft and plugin events to webhook destinations.
The first milestone is a simple end-to-end proof: an event occurs and its data
arrives at a destination. No implementation has been authorized through this map
beyond planning; implementation follows the resulting specification.

## Confirmed choices

- Standalone operation with Minecentral as the default hosted editor.
- Event delivery goes directly from the plugin to destinations, not via Minecentral.
- Existing hooks must keep working when the website is unavailable.
- Local configuration remains possible.
- Temporary editor session consistent with the other Minecentral plugins: open
  with an in-game command, edit in the browser, explicitly apply in Minecraft.
  No account or persistent server registration is required.
- Support generic HTTP JSON destinations and Discord webhooks.
- Select from a server-generated catalog of supported events, including events
  from installed plugins through explicit integrations.
- Provide a developer API for other plugins to register events and supported fields.
- Start with event triggers and data delivery only: no conditions, filters,
  scripting, message designer, or customizable payload templates.
- Fixed JSON structure and explicitly supported event fields. Do not serialize
  entire Java event objects or recursively expose arbitrary server objects.
- Discord wraps the event JSON in a plain message using its required request
  structure; no custom embed designer. Payload-size behavior remains to decide.
- Payments remain disabled in Minecentral. No premium upgrades are implied.

## Quick feasibility findings, not runtime verification

Bukkit/Paper supports custom-event subscriptions and dynamic listener registration.
Automatic discovery and meaningful field extraction are separate problems.
BetterRTP sources expose teleport and failure events; AdvancedModreq sources expose
creation, reply, status, and other ticket events. Installed versions, class loading,
thread context, and event semantics still need verification.

The inspected AdvancedModreq creation path fires its event even when the database
create call returns false. Do not promise successful persistence based on the event
name alone. BetterRTP event subclasses share a parent handler list; listener
registration must handle that without duplicate or unrelated deliveries.

Sources:
- https://docs.papermc.io/paper/dev/custom-events/
- https://hub.spigotmc.org/javadocs/spigot/org/bukkit/plugin/PluginManager.html
- https://docs.papermc.io/paper/dev/handler-lists/
- Local BetterRTP: `/config/BetterRTP/BetterRTP-Core/src/main/java/me/SuperRonanCraft/BetterRTP/references/customEvents/`
- Local AdvancedModreq: `/config/AdvancedModreqCODE/src/main/java/me/superronancraft/advancedmodreq/events/custom/`

These local source checkouts may not exist in future sessions; locate the owning
repositories before repeating or extending source-based conclusions.
