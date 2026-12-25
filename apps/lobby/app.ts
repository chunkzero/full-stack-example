import { command, defineApp } from "#chunk";
import { apps } from "#chunk/apps";

export default defineApp({
  id: "lobby",
  runtime: { machineProfile: "local", maxPlayers: 16 },
  worlds: { clubhouse: { source: "worlds/clubhouse.polar" } },
  destinations: {
    main: { implementation: "default", key: "lobby" },
  },
  commands: {
    play: command("play", {
      handler: (ctx) => {
        ctx.routing.enter(apps.golf.destinations.oakmere);
      },
    }),
  },
});
