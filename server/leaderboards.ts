import { query, v } from "#chunk";
import { findProfile } from "./common.ts";

const size = 10;

/** The top ten of a board; only the course record board depends on `course`. */
export const leaderboard = query({
  args: { board: v.enum("course_record", "holes_in_one", "coins"), course: v.string() },
  returns: v.array(v.object({ name: v.string(), value: v.integer() })),
  handler: ({ db }, { board, course }) => {
    const golfers = db.query("golfers");
    // Golfers are ranked by negated totals, so these leave out the ones with none.
    switch (board) {
      case "coins":
        return golfers
          .withIndex("by_coins", (q) => q.lt("rankCoins", 0))
          .collect(size)
          .map(({ name, coins }) => ({ name, value: coins }));
      case "holes_in_one":
        return golfers
          .withIndex("by_holes_in_one", (q) => q.lt("rankHolesInOne", 0))
          .collect(size)
          .map(({ name, holesInOne }) => ({ name, value: holesInOne }));
      case "course_record":
        return db
          .query("bests")
          .withIndex("by_course", (q) => q.eq("course", course))
          .collect(size)
          .map(({ player, total }) => ({ name: findProfile(db, player)?.name ?? "Player", value: total }));
    }
  },
});
