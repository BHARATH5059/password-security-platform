import React from 'react';
import { Activity } from 'lucide-react';

export default function EntropyMeter({ entropy, crackTime, securityLevel }) {
  const maxEntropy = 128;
  const pct = Math.min((entropy / maxEntropy) * 100, 100);

  const getColor = () => {
    if (entropy < 28) return '#ef4444';
    if (entropy < 50) return '#f97316';
    if (entropy < 72) return '#eab308';
    if (entropy < 90) return '#22c55e';
    return '#00d4ff';
  };

  const color = getColor();

  return (
    <div className="neon-card rounded-xl p-5 space-y-4">
      <div className="flex items-center gap-2">
        <Activity size={16} className="text-cyan-400" />
        <span className="text-sm font-semibold text-slate-300">Entropy Analysis</span>
      </div>

      <div className="flex items-end gap-3">
        <div>
          <span className="text-3xl font-bold font-mono" style={{ color }}>
            {entropy.toFixed(1)}
          </span>
          <span className="text-slate-500 text-sm ml-1">bits</span>
        </div>
        <div className="text-xs text-slate-500 pb-1">/ {maxEntropy} bits max</div>
      </div>

      {/* Entropy bar */}
      <div className="h-2 bg-slate-800 rounded-full overflow-hidden">
        <div className="h-full rounded-full transition-all duration-700"
          style={{
            width: `${pct}%`,
            background: `linear-gradient(90deg, ${color}80, ${color})`,
            boxShadow: `0 0 8px ${color}50`,
          }} />
      </div>

      <div className="grid grid-cols-2 gap-3 text-sm">
        <div className="bg-slate-800/50 rounded-lg p-3">
          <div className="text-slate-500 text-xs mb-1">Crack Time</div>
          <div className="font-mono font-semibold" style={{ color }}>
            {crackTime || '—'}
          </div>
        </div>
        <div className="bg-slate-800/50 rounded-lg p-3">
          <div className="text-slate-500 text-xs mb-1">Security Level</div>
          <div className="font-semibold" style={{ color }}>
            {securityLevel || '—'}
          </div>
        </div>
      </div>

      <div className="text-xs text-slate-600 font-mono">
        Entropy = length × log₂(charset size)
      </div>
    </div>
  );
}
