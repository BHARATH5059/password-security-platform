import React from 'react';
import { Shield, Code, Database, Server, Globe, Lock, CheckCircle, ExternalLink } from 'lucide-react';

const STACK = [
  { label: 'Frontend', items: ['React 18', 'Tailwind CSS', 'Recharts', 'Axios', 'React Router v6'], icon: Globe, color: '#00d4ff' },
  { label: 'Backend', items: ['Java 17', 'Spring Boot 3', 'Spring Security', 'Spring Data JPA', 'BCrypt', 'WebFlux'], icon: Server, color: '#00ff88' },
  { label: 'Database', items: ['PostgreSQL', 'Neon (serverless)', 'Hibernate ORM', 'HikariCP'], icon: Database, color: '#bf00ff' },
  { label: 'Security', items: ['OWASP Standards', 'k-Anonymity (HIBP)', 'SQL Injection Prevention', 'XSS Protection', 'CORS', 'Rate Limiting'], icon: Lock, color: '#f59e0b' },
];

const FEATURES = [
  'Password strength analysis (0-100 score)',
  'Shannon entropy calculation',
  'Dictionary attack detection',
  'Keyboard pattern recognition',
  'Sequential/repeated char detection',
  'Have I Been Pwned integration (k-anonymity)',
  'Cryptographically secure password generation',
  'Multi-algorithm hashing (MD5, SHA-1, SHA-256, SHA-512, BCrypt)',
  'Password history tracking (no reuse of last 5)',
  'Analytics dashboard with Recharts',
  'Cryptography education module',
  'OWASP-compliant REST APIs',
];

const APIS = [
  { method: 'POST', path: '/api/analyze', desc: 'Full password strength analysis' },
  { method: 'POST', path: '/api/generate', desc: 'Generate secure passwords' },
  { method: 'POST', path: '/api/check-breach', desc: 'HIBP breach check (k-anonymity)' },
  { method: 'POST', path: '/api/hash', desc: 'Hash text with any algorithm' },
  { method: 'GET',  path: '/api/dashboard', desc: 'Aggregate analytics data' },
  { method: 'GET',  path: '/api/health', desc: 'Service health check' },
];

export default function About() {
  return (
    <div className="space-y-12 animate-fadeIn max-w-4xl mx-auto">
      <div>
        <div className="flex items-center gap-2 mb-2">
          <Shield size={20} className="text-cyan-400" />
          <h1 className="text-2xl font-bold text-white">About PassIntel</h1>
        </div>
        <p className="text-slate-400 text-sm leading-relaxed max-w-2xl">
          Password Security Intelligence Platform is an enterprise-grade cybersecurity tool built
          for developers and security professionals. It follows OWASP guidelines and integrates
          real-world threat intelligence to evaluate, generate, and educate about password security.
        </p>
      </div>

      {/* Tech stack */}
      <div>
        <h2 className="text-lg font-bold text-white mb-5">Technology Stack</h2>
        <div className="grid md:grid-cols-2 gap-4">
          {STACK.map(({ label, items, icon: Icon, color }) => (
            <div key={label} className="neon-card rounded-xl p-5 space-y-3">
              <div className="flex items-center gap-2">
                <Icon size={15} style={{ color }} />
                <span className="font-semibold text-sm text-white">{label}</span>
              </div>
              <ul className="space-y-1">
                {items.map(item => (
                  <li key={item} className="flex items-center gap-2 text-sm text-slate-400">
                    <div className="w-1 h-1 rounded-full" style={{ background: color }} />
                    {item}
                  </li>
                ))}
              </ul>
            </div>
          ))}
        </div>
      </div>

      {/* Features */}
      <div>
        <h2 className="text-lg font-bold text-white mb-5">Core Features</h2>
        <div className="neon-card rounded-xl p-5">
          <div className="grid md:grid-cols-2 gap-2">
            {FEATURES.map(f => (
              <div key={f} className="flex items-start gap-2 text-sm">
                <CheckCircle size={13} className="text-cyan-400 mt-0.5 flex-shrink-0" />
                <span className="text-slate-300">{f}</span>
              </div>
            ))}
          </div>
        </div>
      </div>

      {/* API Reference */}
      <div>
        <h2 className="text-lg font-bold text-white mb-5">REST API Reference</h2>
        <div className="neon-card rounded-xl p-5 space-y-3">
          {APIS.map(({ method, path, desc }) => (
            <div key={path} className="flex items-center gap-3 p-2.5 rounded-lg hover:bg-slate-800/40 transition-colors">
              <span className={`text-xs font-mono font-bold px-2 py-1 rounded ${
                method === 'GET' ? 'bg-green-500/15 text-green-400' : 'bg-blue-500/15 text-blue-400'
              }`}>
                {method}
              </span>
              <code className="text-sm font-mono text-cyan-300 flex-1">{path}</code>
              <span className="text-xs text-slate-500 hidden sm:block">{desc}</span>
            </div>
          ))}
        </div>
      </div>

      {/* Deployment */}
      <div>
        <h2 className="text-lg font-bold text-white mb-5">Deployment Guide</h2>
        <div className="neon-card rounded-xl p-5 space-y-4 font-mono text-sm">
          {[
            { label: 'Frontend → Vercel', cmd: 'vercel deploy --prod', color: '#00d4ff' },
            { label: 'Backend → Render', cmd: 'git push render main', color: '#00ff88' },
            { label: 'Database → Neon', cmd: 'psql $DATABASE_URL -f schema.sql', color: '#bf00ff' },
          ].map(({ label, cmd, color }) => (
            <div key={label}>
              <div className="text-xs text-slate-500 mb-1">{label}</div>
              <code className="block bg-slate-900/80 rounded-lg p-3 border border-slate-700/50 text-xs"
                style={{ color }}>
                $ {cmd}
              </code>
            </div>
          ))}
        </div>
      </div>

      {/* Security */}
      <div className="neon-card rounded-xl p-5 border-cyan-500/20"
           style={{ borderColor: 'rgba(0,212,255,0.15)' }}>
        <div className="flex items-center gap-2 mb-3">
          <Lock size={15} className="text-cyan-400" />
          <span className="font-semibold text-white text-sm">Security Design Principles</span>
        </div>
        <ul className="space-y-2 text-sm text-slate-400">
          <li>• Passwords never stored in plaintext — BCrypt with cost factor 12</li>
          <li>• HIBP breach check uses k-anonymity — only first 5 SHA-1 chars transmitted</li>
          <li>• All inputs validated and sanitized server-side (Jakarta Validation)</li>
          <li>• SQL injection prevented via JPA parameterized queries</li>
          <li>• XSS protection via Content-Security-Policy headers</li>
          <li>• Rate limiting on all public API endpoints</li>
          <li>• CORS configured to allow only trusted origins</li>
          <li>• Stateless API — no sessions or cookies</li>
        </ul>
      </div>
    </div>
  );
}
