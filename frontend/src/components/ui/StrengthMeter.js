import React from 'react';

const STRENGTH_CONFIG = {
  'Very Weak': { color: '#ef4444', bg: 'rgba(239,68,68,0.15)', border: 'rgba(239,68,68,0.4)', pct: 12 },
  'Weak':      { color: '#f97316', bg: 'rgba(249,115,22,0.15)', border: 'rgba(249,115,22,0.4)', pct: 28 },
  'Fair':      { color: '#eab308', bg: 'rgba(234,179,8,0.15)', border: 'rgba(234,179,8,0.4)', pct: 52 },
  'Good':      { color: '#84cc16', bg: 'rgba(132,204,22,0.15)', border: 'rgba(132,204,22,0.4)', pct: 72 },
  'Strong':    { color: '#22c55e', bg: 'rgba(34,197,94,0.15)', border: 'rgba(34,197,94,0.4)', pct: 88 },
  'Very Strong':{ color: '#00d4ff', bg: 'rgba(0,212,255,0.15)', border: 'rgba(0,212,255,0.4)', pct: 100 },
};

export default function StrengthMeter({ score, strength }) {
  const config = STRENGTH_CONFIG[strength] || STRENGTH_CONFIG['Weak'];
  const bars = ['Very Weak', 'Weak', 'Fair', 'Good', 'Strong', 'Very Strong'];
  const currentIdx = bars.indexOf(strength);

  return (
    <div className="space-y-3">
      {/* Score display */}
      <div className="flex items-center justify-between">
        <span className="text-sm text-slate-400 font-medium">Password Strength</span>
        <div className="flex items-center gap-2">
          <span className="text-2xl font-bold font-mono" style={{ color: config.color }}>
            {score}
          </span>
          <span className="text-slate-500 text-sm">/100</span>
          <span className="px-2 py-0.5 rounded-full text-xs font-semibold"
            style={{ background: config.bg, color: config.color, border: `1px solid ${config.border}` }}>
            {strength}
          </span>
        </div>
      </div>

      {/* Progress bar */}
      <div className="relative h-3 bg-slate-800 rounded-full overflow-hidden border border-slate-700">
        <div
          className="strength-bar h-full rounded-full relative overflow-hidden"
          style={{
            width: `${score}%`,
            background: `linear-gradient(90deg, ${config.color}80, ${config.color})`,
            boxShadow: `0 0 10px ${config.color}60`,
          }}>
          {/* Shimmer */}
          <div className="absolute inset-0 bg-gradient-to-r from-transparent via-white/10 to-transparent"
               style={{ transform: 'skewX(-20deg)' }} />
        </div>
      </div>

      {/* Segment bars */}
      <div className="flex gap-1">
        {bars.map((level, idx) => (
          <div key={level} className="flex-1 h-1.5 rounded-full transition-all duration-500"
            style={{
              background: idx <= currentIdx
                ? (idx === currentIdx ? config.color : `${config.color}60`)
                : '#334155'
            }} />
        ))}
      </div>
    </div>
  );
}
