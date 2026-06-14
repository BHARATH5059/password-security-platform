import React from 'react';
import { Link } from 'react-router-dom';
import { Shield, Lock, Key, BarChart2, FlaskConical, AlertTriangle, ArrowRight, Zap } from 'lucide-react';

const features = [
  {
    icon: Lock,
    title: 'Password Analyzer',
    desc: 'Deep analysis — entropy, patterns, dictionary attacks, breach detection.',
    path: '/analyzer',
    color: '#00d4ff',
  },
  {
    icon: Key,
    title: 'Password Generator',
    desc: 'Cryptographically secure passwords with configurable complexity.',
    path: '/generator',
    color: '#00ff88',
  },
  {
    icon: BarChart2,
    title: 'Analytics Dashboard',
    desc: 'Aggregate insights: strength distribution, entropy trends, breach stats.',
    path: '/dashboard',
    color: '#bf00ff',
  },
  {
    icon: FlaskConical,
    title: 'Cryptography Lab',
    desc: 'Hash functions explained: MD5, SHA-1, SHA-256, BCrypt with live demo.',
    path: '/crypto-lab',
    color: '#f59e0b',
  },
];

const stats = [
  { label: 'Analyses Run', value: '—' },
  { label: 'Algorithms Supported', value: '5' },
  { label: 'OWASP Compliant', value: '✓' },
  { label: 'HIBP Integration', value: 'Live' },
];

export default function Home() {
  return (
    <div className="space-y-16 animate-fadeIn">
      {/* Hero */}
      <div className="text-center space-y-6 py-12">
        <div className="inline-flex items-center gap-2 px-3 py-1 rounded-full text-xs font-mono
            bg-cyan-400/10 text-cyan-400 border border-cyan-400/20 mb-4">
          <Zap size={11} />
          Enterprise-Grade Password Security Intelligence
        </div>
        <h1 className="text-5xl md:text-7xl font-bold tracking-tight">
          <span className="text-white">Password</span>
          <br />
          <span className="neon-text" style={{ textShadow: '0 0 30px rgba(0,212,255,0.5)' }}>
            Security Intel
          </span>
        </h1>
        <p className="text-slate-400 text-lg max-w-2xl mx-auto leading-relaxed">
          Analyze strength, detect breaches, calculate entropy, and generate secure passwords —
          all backed by OWASP standards and real-time threat intelligence.
        </p>
        <div className="flex items-center justify-center gap-4 pt-2">
          <Link to="/analyzer" className="btn-cyber flex items-center gap-2 text-sm px-6 py-3">
            <Shield size={16} />
            Analyze Password
            <ArrowRight size={14} />
          </Link>
          <Link to="/generator" className="btn-ghost flex items-center gap-2 text-sm px-6 py-3">
            <Key size={16} />
            Generate Secure Password
          </Link>
        </div>
      </div>

      {/* Stats */}
      <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
        {stats.map((s) => (
          <div key={s.label} className="neon-card rounded-xl p-4 text-center">
            <div className="text-2xl font-bold font-mono neon-text">{s.value}</div>
            <div className="text-xs text-slate-500 mt-1">{s.label}</div>
          </div>
        ))}
      </div>

      {/* Features */}
      <div>
        <div className="text-center mb-8">
          <h2 className="text-2xl font-bold text-white">Platform Capabilities</h2>
          <p className="text-slate-500 text-sm mt-2">Built for security professionals and developers</p>
        </div>
        <div className="grid md:grid-cols-2 lg:grid-cols-4 gap-5">
          {features.map(({ icon: Icon, title, desc, path, color }) => (
            <Link key={path} to={path}
              className="neon-card rounded-xl p-5 group hover:scale-[1.02] transition-all duration-200 block">
              <div className="w-10 h-10 rounded-lg flex items-center justify-center mb-4"
                style={{ background: `${color}15`, border: `1px solid ${color}30` }}>
                <Icon size={18} style={{ color }} />
              </div>
              <h3 className="font-semibold text-white mb-2">{title}</h3>
              <p className="text-slate-500 text-sm leading-relaxed">{desc}</p>
              <div className="flex items-center gap-1 mt-4 text-xs" style={{ color }}>
                Explore <ArrowRight size={11} />
              </div>
            </Link>
          ))}
        </div>
      </div>

      {/* Security notice */}
      <div className="neon-card rounded-xl p-5 flex items-start gap-3 border-yellow-500/20"
           style={{ borderColor: 'rgba(234,179,8,0.2)', background: 'rgba(234,179,8,0.04)' }}>
        <AlertTriangle size={16} className="text-yellow-400 mt-0.5 flex-shrink-0" />
        <div>
          <div className="text-sm font-semibold text-yellow-400 mb-1">Security Notice</div>
          <p className="text-slate-400 text-xs leading-relaxed">
            Passwords are never stored in plain text. All analysis happens securely —
            breach checks use the k-anonymity model (only the first 5 SHA-1 characters are transmitted).
            No plain-text passwords leave your browser.
          </p>
        </div>
      </div>
    </div>
  );
}
