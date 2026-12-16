import { useState } from "react";
import type { WeekBucket } from "../data/stats";
import { fmtLbs } from "../data/stats";

const W = 640;
const H = 200;
const PAD_B = 28;
const PAD_T = 12;

/** Weekly volume bars, with a data table view for screen readers and anyone who prefers numbers. */
export function WeeklyChart({ weeks }: { weeks: WeekBucket[] }) {
  const [asTable, setAsTable] = useState(false);
  const max = Math.max(1, ...weeks.map((w) => w.volume));
  const bw = W / weeks.length;
  const label = (t: number) => new Date(t).toLocaleDateString(undefined, { month: "short", day: "numeric" });

  return (
    <figure className="chart">
      <div className="row-between">
        <figcaption className="h4">Weekly volume lifted</figcaption>
        <button className="link" onClick={() => setAsTable((v) => !v)} aria-pressed={asTable}>
          {asTable ? "Show chart" : "Show as table"}
        </button>
      </div>
      {asTable ? (
        <table className="data-table">
          <thead>
            <tr><th scope="col">Week of</th><th scope="col">Workouts</th><th scope="col">Volume</th></tr>
          </thead>
          <tbody>
            {weeks.map((w) => (
              <tr key={w.start}><th scope="row">{label(w.start)}</th><td className="num">{w.sessions}</td><td className="num">{fmtLbs(w.volume)}</td></tr>
            ))}
          </tbody>
        </table>
      ) : (
        <svg viewBox={`0 0 ${W} ${H}`} role="img" aria-label={`Bar chart of weekly volume for the last ${weeks.length} weeks. Highest week: ${fmtLbs(max)}.`}>
          <line x1={0} x2={W} y1={H - PAD_B} y2={H - PAD_B} className="axis" />
          {weeks.map((w, i) => {
            const h = ((H - PAD_B - PAD_T) * w.volume) / max;
            const x = i * bw + bw * 0.18;
            return (
              <g key={w.start}>
                <title>{`Week of ${label(w.start)}: ${w.sessions} workouts, ${fmtLbs(w.volume)}`}</title>
                <rect x={x} y={H - PAD_B - h} width={bw * 0.64} height={Math.max(h, w.volume > 0 ? 2 : 0)} rx={4} className={i === weeks.length - 1 ? "bar current" : "bar"} />
                {(i % 2 === weeks.length % 2 || weeks.length <= 8) && (
                  <text x={x + bw * 0.32} y={H - 8} textAnchor="middle" className="tick">{label(w.start)}</text>
                )}
              </g>
            );
          })}
        </svg>
      )}
    </figure>
  );
}
