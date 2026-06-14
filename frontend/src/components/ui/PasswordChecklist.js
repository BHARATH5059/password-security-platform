import React from 'react';
import { Check, X, AlertTriangle } from 'lucide-react';

function Check_({ pass, label, value }) {
  return (
    <div className="flex items-center justify-between p-2.5 rounded-lg"
      style={{ background: pass ? 'rgba(34,197,94,0.07)' : 'rgba(239,68,68,0.07)' }}>
      <div className="flex items-center gap-2 text-sm">
        {pass
          ? <Check size={13} className="text-green-400" />
          : <X size={13} className="text-red-400" />
        }
        <span className={pass ? 'text-slate-300' : 'text-slate-500'}>{label}</span>
      </div>
      {value !== undefined && (
        <span className={`text-xs font-mono font-semibold ${pass ? 'text-green-400' : 'text-red-400'}`}>
          {value}
        </span>
      )}
    </div>
  );
}

function Warn({ warn, label }) {
  return (
    <div className="flex items-center gap-2 p-2.5 rounded-lg text-sm"
      style={{ background: warn ? 'rgba(239,68,68,0.07)' : 'rgba(34,197,94,0.07)' }}>
      {warn
        ? <AlertTriangle size={13} className="text-red-400" />
        : <Check size={13} className="text-green-400" />
      }
      <span className={warn ? 'text-red-300' : 'text-slate-500 line-through'}>{label}</span>
    </div>
  );
}

export default function PasswordChecklist({ data }) {
  if (!data) return null;
  return (
    <div className="neon-card rounded-xl p-5 space-y-3">
      <h3 className="text-sm font-semibold text-slate-300 mb-3">Character Analysis</h3>
      <div className="space-y-1.5">
        <Check_ pass={data.length >= 8} label="Minimum 8 characters" value={`${data.length} chars`} />
        <Check_ pass={data.length >= 12} label="Recommended 12+ characters" />
        <Check_ pass={data.hasUppercase} label="Uppercase letters (A-Z)" />
        <Check_ pass={data.hasLowercase} label="Lowercase letters (a-z)" />
        <Check_ pass={data.hasDigits} label="Numbers (0-9)" />
        <Check_ pass={data.hasSpecialChars} label="Special characters (!@#$)" />
      </div>
      <div className="border-t border-slate-700/50 pt-3 space-y-1.5">
        <h4 className="text-xs text-slate-500 uppercase tracking-wide mb-2">Pattern Detection</h4>
        <Warn warn={data.isCommonPassword} label="Common password detected" />
        <Warn warn={data.hasKeyboardPattern} label="Keyboard pattern detected" />
        <Warn warn={data.hasSequentialPattern} label="Sequential pattern detected" />
        <Warn warn={data.hasRepeatedChars} label="Repeated characters detected" />
        <Warn warn={data.isDictionaryWord} label="Dictionary word detected" />
      </div>
    </div>
  );
}
