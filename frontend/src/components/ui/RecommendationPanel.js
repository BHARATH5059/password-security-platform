import React from 'react';
import { AlertTriangle, CheckCircle, XCircle, Lightbulb } from 'lucide-react';

export default function RecommendationPanel({ recommendations, weaknesses }) {
  return (
    <div className="grid md:grid-cols-2 gap-4">
      {/* Weaknesses */}
      {weaknesses && weaknesses.length > 0 && (
        <div className="neon-card rounded-xl p-5 space-y-3">
          <div className="flex items-center gap-2">
            <XCircle size={16} className="text-red-400" />
            <span className="text-sm font-semibold text-slate-300">Issues Found</span>
            <span className="ml-auto text-xs px-2 py-0.5 rounded-full bg-red-500/10 text-red-400 border border-red-500/20">
              {weaknesses.length}
            </span>
          </div>
          <ul className="space-y-2">
            {weaknesses.map((w, i) => (
              <li key={i} className="flex items-start gap-2 text-sm">
                <AlertTriangle size={13} className="text-red-400 mt-0.5 flex-shrink-0" />
                <span className="text-slate-300">{w}</span>
              </li>
            ))}
          </ul>
        </div>
      )}

      {/* Recommendations */}
      {recommendations && recommendations.length > 0 && (
        <div className="neon-card rounded-xl p-5 space-y-3">
          <div className="flex items-center gap-2">
            <Lightbulb size={16} className="text-yellow-400" />
            <span className="text-sm font-semibold text-slate-300">Recommendations</span>
          </div>
          <ul className="space-y-2">
            {recommendations.map((r, i) => (
              <li key={i} className="flex items-start gap-2 text-sm">
                <CheckCircle size={13} className="text-cyan-400 mt-0.5 flex-shrink-0" />
                <span className="text-slate-300">{r}</span>
              </li>
            ))}
          </ul>
        </div>
      )}
    </div>
  );
}
