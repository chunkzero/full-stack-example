import { query, v } from "#chunk";

/** Each course's name and the par of every hole, by course id. */
export const courses: Record<string, { name: string; pars: number[] }> = {
  oakmere: { name: "Oakmere Links", pars: [2, 3, 3, 4, 3, 3, 3, 3, 4] },
};

export const course = query({
  args: { course: v.string() },
  returns: v.nullable(v.object({ name: v.string(), pars: v.array(v.integer()) })),
  handler: (_ctx, { course }) => courses[course] ?? null,
});
