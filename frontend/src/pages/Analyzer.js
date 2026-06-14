import React, { useState, useCallback } from 'react';
import { Eye, EyeOff, Shield, AlertTriangle, CheckCircle, Loader, Wifi, WifiOff } from 'lucide-react';
import { passwordApi } from '../api/client';
import StrengthMeter from '../components/ui/StrengthMeter';
import EntropyMeter from '../components/ui/EntropyMeter';
import PasswordChecklist from '../components/ui/PasswordChecklist';
import RecommendationPanel from '../components/ui/RecommendationPanel';

export default function Analyzer() {
  const [password, setPassword] = useState('');
  const [showPassword, setShowPassword] = useState(false);
  const [loading, setLoading] = useState(false);
  const [breachLoading, setBreachLoading] = useState(false);
  const [result, setResult] = useState(null);
  const [breachResult, setBreachResult] = useState(null);
  const [error, setError] = useState('');

  const analyze = useCallback(async () => {
    if (!password) return;
    setLoading(true);
    setError('');
    setBreachResult(null);
    try {
      const res = await passwordApi.analyze(password);
      setResult(res.data);
    } catch (e) {
      setError(e.message);
    } finally {
      setLoading(false);
    }
  }, [password]);

  const checkBreach = async () => {
    if (!password) return;
    setBreachLoading(true);
    try {
      const res = await passwordApi.checkBreach(password);
      setBreachResult(res.data);
    } catch (e) {
      setBreachResult({ error: e.message });
    } finally {
      setBreachLoading(false);
    }
  };

  const handleKeyDown = (e) => {
    if (e.key === 'Enter') analyze();
  };

  return (
    <div className="space-y-8 animate-fadeIn max-w-5xl mx-auto">
      {/* Header */}
      <div>
        <div className="flex items-center gap-2 mb-2">
          <Shield size={20} className="text-cyan-400" />
          <h1 className="text-2xl font-bold text-white">Password Strength Analyzer</h1>
        </div>
        <p className="text-slate-500 text-sm">
          Deep analysis: entropy, patterns, dictionary attacks, character composition
        </p>
      </div>

      {/* Input */}
      <div className="neon-card rounded-xl p-6 space-y-4">
        <label className="block text-sm font-medium text-slate-400">Enter Password to Analyze</label>
        <div className="relative">
          <input
            type={showPassword ? 'text' : 'password'}
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            onKeyDown={handleKeyDown}
            placeholder="Type your password here..."
            className="cyber-input pr-12 text-base"
            autoComplete="off"
            autoCorrect="off"
            autoCapitalize="off"
            spellCheck="false"
          />
          <button
            onClick={() => setShowPassword(!showPassword)}
            className="absolute right-3 top-1/2 -translate-y-1/2 text-slate-500 hover:text-slate-300 transition-colors">
            {showPassword ? <EyeOff size={18} /> : <Eye size={18} />}
          </button>
        </div>

        {/* Char count display */}
        {password && (
          <div className="flex items-center gap-4 text-xs text-slate-500 font-mono">
            <span>Length: <span className="text-cyan-400">{password.length}</span></span>
            <span>Unique: <span className="text-cyan-400">{new Set(password).size}</span></span>
          </div>
        )}

        <div className="flex gap-3">
          <button
            onClick={analyze}
            disabled={!password || loading}
            className="btn-cyber flex items-center gap-2">
            {loading ? <Loader size={15} className="animate-spin" /> : <Shield size={15} />}
            {loading ? 'Analyzing...' : 'Analyze Password'}
          </button>
          <button
            onClick={checkBreach}
            disabled={!password || breachLoading}
            className="btn-ghost flex items-center gap-2 text-sm">
            {breachLoading ? <Loader size={14} className="animate-spin" /> : <Wifi size={14} />}
            Check Breaches
          </button>
        </div>

        {error && (
          <div className="flex items-center gap-2 text-red-400 text-sm p-3 rounded-lg bg-red-400/10 border border-red-400/20">
            <AlertTriangle size={14} />
            {error}
          </div>
        )}
      </div>

      {/* Breach result */}
      {breachResult && (
        <div className={`neon-card rounded-xl p-5 border ${
          breachResult.error ? 'border-slate-600' :
          breachResult.compromised ? 'border-red-500/40' : 'border-green-500/30'
        }`}>
          {breachResult.error ? (
            <div className="flex items-center gap-2 text-slate-400 text-sm">
              <WifiOff size={15} />
              <span>{breachResult.error}</span>
            </div>
          ) : breachResult.compromised ? (
            <div className="flex items-start gap-3">
              <AlertTriangle size={18} className="text-red-400 mt-0.5" />
              <div>
                <div className="font-semibold text-red-400">Password Compromised!</div>
                <div className="text-sm text-slate-400 mt-1">{breachResult.message}</div>
                <div className="flex items-center gap-3 mt-2 text-xs">
                  <span className="text-slate-500">Breaches: <span className="text-red-400 font-mono">{breachResult.breachCount?.toLocaleString()}</span></span>
                  <span className="px-2 py-0.5 rounded bg-red-500/10 text-red-400 border border-red-500/20">
                    Risk: {breachResult.riskLevel}
                  </span>
                </div>
              </div>
            </div>
          ) : (
            <div className="flex items-start gap-3">
              <CheckCircle size={18} className="text-green-400 mt-0.5" />
              <div>
                <div className="font-semibold text-green-400">Not Found in Breaches</div>
                <div className="text-sm text-slate-400 mt-1">{breachResult.message}</div>
              </div>
            </div>
          )}
        </div>
      )}

      {/* Analysis results */}
      {result && (
        <div className="space-y-6 animate-slideUp">
          {/* Strength meter */}
          <div className="neon-card rounded-xl p-6">
            <StrengthMeter score={result.score} strength={result.strength} />
          </div>

          {/* Entropy + Checklist */}
          <div className="grid md:grid-cols-2 gap-5">
            <EntropyMeter
              entropy={result.entropy}
              crackTime={result.estimatedCrackTime}
              securityLevel={result.securityLevel}
            />
            <PasswordChecklist data={result} />
          </div>

          {/* Char set info */}
          <div className="neon-card rounded-xl p-5 grid grid-cols-2 md:grid-cols-4 gap-4 text-center">
            {[
              { label: 'Length', value: result.length },
              { label: 'Charset Size', value: result.characterSetSize },
              { label: 'Entropy', value: `${result.entropy} bits` },
              { label: 'Crack Time', value: result.estimatedCrackTime },
            ].map(({ label, value }) => (
              <div key={label}>
                <div className="text-lg font-bold font-mono neon-text">{value}</div>
                <div className="text-xs text-slate-500 mt-1">{label}</div>
              </div>
            ))}
          </div>

          {/* Recommendations */}
          <RecommendationPanel
            recommendations={result.recommendations}
            weaknesses={result.weaknesses}
          />
        </div>
      )}

      {!result && !loading && (
        <div className="text-center py-12 text-slate-600">
          <Shield size={48} className="mx-auto mb-4 opacity-20" />
          <p className="text-sm">Enter a password above to begin analysis</p>
        </div>
      )}
    </div>
  );
}
