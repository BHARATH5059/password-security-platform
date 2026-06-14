import React, { useState } from 'react';
import { Key, Copy, RefreshCw, Check, Loader, Settings } from 'lucide-react';
import { passwordApi } from '../api/client';

function ToggleSwitch({ label, checked, onChange }) {
  return (
    <label className="flex items-center justify-between cursor-pointer p-3 rounded-lg
                      bg-slate-800/50 hover:bg-slate-800 transition-colors select-none">
      <span className="text-sm text-slate-300">{label}</span>
      <div onClick={() => onChange(!checked)}
        className={`w-10 h-5 rounded-full relative transition-colors duration-200 ${
          checked ? 'bg-cyan-500' : 'bg-slate-600'}`}>
        <div className={`absolute top-0.5 w-4 h-4 bg-white rounded-full shadow transition-transform duration-200 ${
          checked ? 'translate-x-5' : 'translate-x-0.5'}`} />
      </div>
    </label>
  );
}

function PasswordCard({ password, index }) {
  const [copied, setCopied] = useState(false);
  const copy = () => {
    navigator.clipboard.writeText(password);
    setCopied(true);
    setTimeout(() => setCopied(false), 2000);
  };
  return (
    <div className="neon-card rounded-lg p-3 flex items-center gap-3 group">
      <span className="text-xs text-slate-600 w-5 font-mono">{index + 1}.</span>
      <code className="flex-1 text-sm font-mono text-cyan-300 break-all">{password}</code>
      <button onClick={copy}
        className="flex-shrink-0 p-1.5 rounded text-slate-500 hover:text-cyan-400 transition-colors">
        {copied ? <Check size={14} className="text-green-400" /> : <Copy size={14} />}
      </button>
    </div>
  );
}

export default function Generator() {
  const [options, setOptions] = useState({
    length: 16,
    includeUppercase: true,
    includeLowercase: true,
    includeDigits: true,
    includeSymbols: true,
    count: 5,
  });
  const [loading, setLoading] = useState(false);
  const [result, setResult] = useState(null);
  const [error, setError] = useState('');

  const generate = async () => {
    setLoading(true);
    setError('');
    try {
      const res = await passwordApi.generate(options);
      setResult(res.data);
    } catch (e) {
      setError(e.message);
    } finally {
      setLoading(false);
    }
  };

  const set = (key, val) => setOptions(prev => ({ ...prev, [key]: val }));

  return (
    <div className="space-y-8 animate-fadeIn max-w-3xl mx-auto">
      <div>
        <div className="flex items-center gap-2 mb-2">
          <Key size={20} className="text-green-400" />
          <h1 className="text-2xl font-bold text-white">Secure Password Generator</h1>
        </div>
        <p className="text-slate-500 text-sm">
          Cryptographically secure passwords using SecureRandom — suitable for production use
        </p>
      </div>

      {/* Config */}
      <div className="neon-card rounded-xl p-6 space-y-5">
        <div className="flex items-center gap-2 text-sm font-semibold text-slate-400">
          <Settings size={14} />
          Configuration
        </div>

        {/* Length slider */}
        <div className="space-y-2">
          <div className="flex items-center justify-between text-sm">
            <span className="text-slate-400">Password Length</span>
            <span className="font-mono text-cyan-400 font-bold text-lg">{options.length}</span>
          </div>
          <input type="range" min={8} max={64} value={options.length}
            onChange={e => set('length', parseInt(e.target.value))}
            className="w-full h-2 rounded-full appearance-none cursor-pointer"
            style={{ background: `linear-gradient(to right, #0ea5e9 ${((options.length - 8) / 56) * 100}%, #334155 0%)` }}
          />
          <div className="flex justify-between text-xs text-slate-600 font-mono">
            <span>8</span><span>16</span><span>32</span><span>64</span>
          </div>
        </div>

        {/* Count slider */}
        <div className="space-y-2">
          <div className="flex items-center justify-between text-sm">
            <span className="text-slate-400">Number of Passwords</span>
            <span className="font-mono text-cyan-400 font-bold text-lg">{options.count}</span>
          </div>
          <input type="range" min={1} max={10} value={options.count}
            onChange={e => set('count', parseInt(e.target.value))}
            className="w-full h-2 rounded-full appearance-none cursor-pointer"
            style={{ background: `linear-gradient(to right, #0ea5e9 ${((options.count - 1) / 9) * 100}%, #334155 0%)` }}
          />
        </div>

        {/* Toggles */}
        <div className="grid grid-cols-2 gap-2">
          <ToggleSwitch label="Uppercase (A-Z)" checked={options.includeUppercase}
            onChange={v => set('includeUppercase', v)} />
          <ToggleSwitch label="Lowercase (a-z)" checked={options.includeLowercase}
            onChange={v => set('includeLowercase', v)} />
          <ToggleSwitch label="Numbers (0-9)" checked={options.includeDigits}
            onChange={v => set('includeDigits', v)} />
          <ToggleSwitch label="Symbols (!@#$)" checked={options.includeSymbols}
            onChange={v => set('includeSymbols', v)} />
        </div>

        <button onClick={generate} disabled={loading}
          className="btn-cyber w-full flex items-center justify-center gap-2">
          {loading
            ? <><Loader size={15} className="animate-spin" /> Generating...</>
            : <><RefreshCw size={15} /> Generate Passwords</>
          }
        </button>

        {error && (
          <p className="text-red-400 text-sm text-center">{error}</p>
        )}
      </div>

      {/* Results */}
      {result && (
        <div className="space-y-4 animate-slideUp">
          {/* Stats */}
          <div className="grid grid-cols-3 gap-3">
            {[
              { label: 'Length', value: result.length },
              { label: 'Avg Entropy', value: `${result.averageEntropy} bits` },
              { label: 'Strength', value: result.strengthRating },
            ].map(({ label, value }) => (
              <div key={label} className="neon-card rounded-lg p-3 text-center">
                <div className="font-mono font-bold neon-text text-sm">{value}</div>
                <div className="text-xs text-slate-600 mt-1">{label}</div>
              </div>
            ))}
          </div>

          {/* Password list */}
          <div className="space-y-2">
            <div className="text-sm font-medium text-slate-400 mb-3">
              {result.passwords?.length} Generated Password{result.passwords?.length !== 1 ? 's' : ''}
            </div>
            {result.passwords?.map((pw, i) => (
              <PasswordCard key={i} password={pw} index={i} />
            ))}
          </div>

          <p className="text-xs text-slate-600 text-center">
            Click the copy icon to copy any password to clipboard
          </p>
        </div>
      )}
    </div>
  );
}
