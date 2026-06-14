import React, { useState } from 'react';
import { FlaskConical, Copy, Check, Loader, Info, AlertTriangle, Shield, Lock } from 'lucide-react';
import { passwordApi } from '../api/client';

const ALGO_INFO = {
  'MD5': {
    bits: 128,
    year: 1992,
    status: 'broken',
    color: '#ef4444',
    label: 'Broken',
    desc: 'MD5 produces a 128-bit hash. Cryptographically broken since 2004 — collision attacks are trivial. Never use for passwords or security-sensitive applications.',
    useCase: 'Legacy checksums, non-security file verification only.',
  },
  'SHA-1': {
    bits: 160,
    year: 1995,
    status: 'deprecated',
    color: '#f97316',
    label: 'Deprecated',
    desc: 'SHA-1 produces a 160-bit hash. Google demonstrated a practical collision (SHAttered) in 2017. Deprecated by NIST and major browsers.',
    useCase: 'Legacy systems. Do not use for new implementations.',
  },
  'SHA-256': {
    bits: 256,
    year: 2001,
    status: 'secure',
    color: '#eab308',
    label: 'Secure (needs salt)',
    desc: 'SHA-256 produces a 256-bit hash. Part of SHA-2 family. Cryptographically secure but too fast for password hashing — must be combined with a unique salt.',
    useCase: 'Digital signatures, TLS certificates, data integrity. NOT direct password storage.',
  },
  'SHA-512': {
    bits: 512,
    year: 2001,
    status: 'secure',
    color: '#84cc16',
    label: 'Secure (needs salt)',
    desc: 'SHA-512 produces a 512-bit hash. Stronger than SHA-256 and faster on 64-bit CPUs. Still too fast for standalone password hashing.',
    useCase: 'High-security data integrity, HMAC. NOT direct password storage.',
  },
  'BCrypt': {
    bits: 184,
    year: 1999,
    status: 'recommended',
    color: '#00d4ff',
    label: 'Recommended',
    desc: 'BCrypt is an adaptive password hashing function with built-in salt. The cost factor (work factor) can be increased as hardware improves, making it future-proof.',
    useCase: 'Password storage — the industry standard for password hashing.',
  },
};

const STATUS_BADGE = {
  broken:      'bg-red-500/15 text-red-400 border-red-500/30',
  deprecated:  'bg-orange-500/15 text-orange-400 border-orange-500/30',
  secure:      'bg-yellow-500/15 text-yellow-400 border-yellow-500/30',
  recommended: 'bg-cyan-500/15 text-cyan-400 border-cyan-500/30',
};

function HashRow({ algo, hash, info }) {
  const [copied, setCopied] = useState(false);
  const copy = () => {
    navigator.clipboard.writeText(hash);
    setCopied(true);
    setTimeout(() => setCopied(false), 2000);
  };
  return (
    <div className="neon-card rounded-xl p-4 space-y-3">
      <div className="flex items-center justify-between">
        <div className="flex items-center gap-2">
          <span className="font-mono font-bold text-sm" style={{ color: info?.color || '#94a3b8' }}>
            {algo}
          </span>
          {info && (
            <span className={`text-xs px-2 py-0.5 rounded-full border ${STATUS_BADGE[info.status]}`}>
              {info.label}
            </span>
          )}
          {info && (
            <span className="text-xs text-slate-600">{info.bits}-bit</span>
          )}
        </div>
        <button onClick={copy} className="p-1.5 text-slate-500 hover:text-cyan-400 transition-colors">
          {copied ? <Check size={13} className="text-green-400" /> : <Copy size={13} />}
        </button>
      </div>
      <code className="block text-xs font-mono text-slate-300 break-all leading-relaxed
                        bg-slate-900/60 rounded-lg p-3 border border-slate-700/50">
        {hash}
      </code>
      {info && (
        <p className="text-xs text-slate-500 leading-relaxed">{info.desc}</p>
      )}
    </div>
  );
}

const EDUCATION_SECTIONS = [
  {
    icon: Lock,
    title: 'What is Hashing?',
    color: '#00d4ff',
    content: `A hash function is a one-way mathematical function that converts any input into a fixed-size output (digest). 
It is deterministic (same input = same output), fast to compute, but computationally infeasible to reverse.
Key properties: Pre-image resistance, Second pre-image resistance, Collision resistance.`,
  },
  {
    icon: Shield,
    title: 'Why Salting Matters',
    color: '#00ff88',
    content: `A salt is a random value added to a password before hashing. Without salting, identical passwords 
produce identical hashes — enabling rainbow table attacks. With a unique salt per password, 
attackers must brute-force each password individually. BCrypt generates its own salt automatically.`,
  },
  {
    icon: AlertTriangle,
    title: 'Password Storage Best Practices',
    color: '#f59e0b',
    content: `1. NEVER store plaintext passwords.
2. Use BCrypt, Argon2id, or scrypt — not MD5/SHA-1/SHA-256 directly.
3. Use a unique salt per password (BCrypt does this automatically).
4. Set a cost factor of ≥12 for BCrypt.
5. Enforce minimum length (≥8 chars, preferably 12+).
6. Check passwords against known breach databases (HIBP).
7. Implement rate limiting and account lockout.`,
  },
];

export default function CryptoLab() {
  const [text, setText] = useState('');
  const [selectedAlgos, setSelectedAlgos] = useState(['MD5', 'SHA-1', 'SHA-256', 'SHA-512', 'BCrypt']);
  const [loading, setLoading] = useState(false);
  const [result, setResult] = useState(null);
  const [error, setError] = useState('');

  const toggleAlgo = (algo) => {
    setSelectedAlgos(prev =>
      prev.includes(algo) ? prev.filter(a => a !== algo) : [...prev, algo]
    );
  };

  const hashText = async () => {
    if (!text.trim()) return;
    setLoading(true);
    setError('');
    try {
      const res = await passwordApi.hash(text, selectedAlgos);
      setResult(res.data);
    } catch (e) {
      setError(e.message);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="space-y-10 animate-fadeIn max-w-4xl mx-auto">
      {/* Header */}
      <div>
        <div className="flex items-center gap-2 mb-2">
          <FlaskConical size={20} className="text-yellow-400" />
          <h1 className="text-2xl font-bold text-white">Cryptography Lab</h1>
        </div>
        <p className="text-slate-500 text-sm">
          Live hashing demonstration — explore MD5, SHA-1, SHA-256, SHA-512, and BCrypt
        </p>
      </div>

      {/* Live hash demo */}
      <div className="neon-card rounded-xl p-6 space-y-5">
        <div className="flex items-center gap-2 text-sm font-semibold text-slate-300">
          <FlaskConical size={14} className="text-yellow-400" />
          Live Hash Generator
        </div>

        <div>
          <label className="block text-xs text-slate-500 mb-2 uppercase tracking-wide">
            Input Text
          </label>
          <input
            type="text"
            value={text}
            onChange={e => setText(e.target.value)}
            onKeyDown={e => e.key === 'Enter' && hashText()}
            placeholder="Enter any text to hash..."
            className="cyber-input"
          />
        </div>

        {/* Algorithm selector */}
        <div>
          <label className="block text-xs text-slate-500 mb-2 uppercase tracking-wide">
            Select Algorithms
          </label>
          <div className="flex flex-wrap gap-2">
            {Object.keys(ALGO_INFO).map(algo => {
              const info = ALGO_INFO[algo];
              const active = selectedAlgos.includes(algo);
              return (
                <button key={algo} onClick={() => toggleAlgo(algo)}
                  className={`px-3 py-1.5 rounded-lg text-xs font-mono font-semibold border transition-all ${
                    active
                      ? 'text-white'
                      : 'text-slate-500 bg-transparent border-slate-700 hover:border-slate-500'
                  }`}
                  style={active ? {
                    background: `${info.color}20`,
                    borderColor: `${info.color}50`,
                    color: info.color,
                  } : {}}>
                  {algo}
                </button>
              );
            })}
          </div>
        </div>

        <button onClick={hashText} disabled={!text.trim() || loading || selectedAlgos.length === 0}
          className="btn-cyber flex items-center gap-2">
          {loading ? <Loader size={15} className="animate-spin" /> : <FlaskConical size={15} />}
          {loading ? 'Hashing...' : 'Generate Hashes'}
        </button>

        {error && (
          <p className="text-red-400 text-sm flex items-center gap-2">
            <AlertTriangle size={13} /> {error}
          </p>
        )}
      </div>

      {/* Hash results */}
      {result && (
        <div className="space-y-4 animate-slideUp">
          <div className="flex items-center gap-2 text-sm">
            <span className="text-slate-400">Input:</span>
            <code className="font-mono text-cyan-300 bg-slate-800 px-2 py-0.5 rounded">
              "{result.originalText}"
            </code>
          </div>
          <div className="space-y-3">
            {Object.entries(result.hashes || {}).map(([algo, hash]) => (
              <HashRow key={algo} algo={algo} hash={hash} info={ALGO_INFO[algo]} />
            ))}
          </div>
        </div>
      )}

      {/* Education sections */}
      <div className="space-y-6">
        <div className="flex items-center gap-2">
          <Info size={16} className="text-cyan-400" />
          <h2 className="text-lg font-bold text-white">Cryptography Fundamentals</h2>
        </div>
        <div className="space-y-4">
          {EDUCATION_SECTIONS.map(({ icon: Icon, title, color, content }) => (
            <div key={title} className="neon-card rounded-xl p-5 space-y-3">
              <div className="flex items-center gap-2">
                <div className="w-7 h-7 rounded-lg flex items-center justify-center"
                  style={{ background: `${color}15`, border: `1px solid ${color}30` }}>
                  <Icon size={13} style={{ color }} />
                </div>
                <h3 className="font-semibold text-white text-sm">{title}</h3>
              </div>
              <pre className="text-sm text-slate-400 leading-relaxed whitespace-pre-wrap font-sans">
                {content}
              </pre>
            </div>
          ))}
        </div>
      </div>

      {/* Algorithm comparison table */}
      <div className="neon-card rounded-xl p-6 space-y-4">
        <h3 className="text-sm font-semibold text-slate-300">Algorithm Comparison</h3>
        <div className="overflow-x-auto">
          <table className="w-full text-xs text-left">
            <thead>
              <tr className="border-b border-slate-700/50">
                {['Algorithm', 'Output Size', 'Year', 'Speed', 'Password Use', 'Status'].map(h => (
                  <th key={h} className="pb-3 pr-4 text-slate-500 font-medium uppercase tracking-wide">{h}</th>
                ))}
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-800">
              {[
                { algo: 'MD5', size: '128 bit', year: 1992, speed: 'Very Fast', pwd: '❌ Never', status: 'Broken', color: '#ef4444' },
                { algo: 'SHA-1', size: '160 bit', year: 1995, speed: 'Very Fast', pwd: '❌ Never', status: 'Deprecated', color: '#f97316' },
                { algo: 'SHA-256', size: '256 bit', year: 2001, speed: 'Fast', pwd: '⚠️ With salt', status: 'Secure', color: '#eab308' },
                { algo: 'SHA-512', size: '512 bit', year: 2001, speed: 'Fast (64-bit)', pwd: '⚠️ With salt', status: 'Secure', color: '#84cc16' },
                { algo: 'BCrypt', size: '184 bit', year: 1999, speed: 'Slow (adaptive)', pwd: '✅ Recommended', status: 'Recommended', color: '#00d4ff' },
              ].map(row => (
                <tr key={row.algo}>
                  <td className="py-2.5 pr-4 font-mono font-semibold" style={{ color: row.color }}>{row.algo}</td>
                  <td className="py-2.5 pr-4 text-slate-400 font-mono">{row.size}</td>
                  <td className="py-2.5 pr-4 text-slate-400">{row.year}</td>
                  <td className="py-2.5 pr-4 text-slate-400">{row.speed}</td>
                  <td className="py-2.5 pr-4">{row.pwd}</td>
                  <td className="py-2.5 pr-4">
                    <span className={`px-2 py-0.5 rounded-full border text-xs ${STATUS_BADGE[row.status.toLowerCase()] || 'text-slate-400'}`}>
                      {row.status}
                    </span>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}
