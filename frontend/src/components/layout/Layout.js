import React, { useState } from 'react';
import { Link, useLocation } from 'react-router-dom';
import { Shield, BarChart2, Key, FlaskConical, Info, Lock, Menu, X, Zap } from 'lucide-react';

const navItems = [
  { path: '/', label: 'Home', icon: Shield },
  { path: '/analyzer', label: 'Analyzer', icon: Lock },
  { path: '/generator', label: 'Generator', icon: Key },
  { path: '/dashboard', label: 'Dashboard', icon: BarChart2 },
  { path: '/crypto-lab', label: 'Crypto Lab', icon: FlaskConical },
  { path: '/about', label: 'About', icon: Info },
];

export default function Layout({ children }) {
  const location = useLocation();
  const [mobileOpen, setMobileOpen] = useState(false);

  return (
    <div className="min-h-screen cyber-bg text-slate-200">
      {/* Top navbar */}
      <nav className="fixed top-0 left-0 right-0 z-50 border-b border-slate-700/50"
           style={{ background: 'rgba(8, 15, 30, 0.95)', backdropFilter: 'blur(10px)' }}>
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="flex items-center justify-between h-16">
            {/* Logo */}
            <Link to="/" className="flex items-center gap-2 group">
              <div className="w-8 h-8 rounded-lg flex items-center justify-center"
                   style={{ background: 'linear-gradient(135deg, #0ea5e9, #00d4ff)', boxShadow: '0 0 15px rgba(0,212,255,0.4)' }}>
                <Shield size={16} className="text-white" />
              </div>
              <span className="font-bold text-white hidden sm:block">
                Pass<span className="neon-text">Intel</span>
              </span>
              <span className="text-xs text-slate-500 hidden lg:block font-mono border border-slate-700 px-1 rounded">
                v1.0
              </span>
            </Link>

            {/* Desktop nav */}
            <div className="hidden md:flex items-center gap-1">
              {navItems.map(({ path, label, icon: Icon }) => {
                const active = location.pathname === path;
                return (
                  <Link key={path} to={path}
                    className={`flex items-center gap-1.5 px-3 py-2 rounded-md text-sm font-medium transition-all ${
                      active
                        ? 'text-cyan-400 bg-cyan-400/10 border border-cyan-400/20'
                        : 'text-slate-400 hover:text-slate-200 hover:bg-slate-800'
                    }`}>
                    <Icon size={14} />
                    {label}
                  </Link>
                );
              })}
            </div>

            {/* Status indicator */}
            <div className="hidden md:flex items-center gap-2">
              <div className="flex items-center gap-1.5 text-xs text-slate-400">
                <div className="w-2 h-2 rounded-full bg-green-400 animate-pulse" />
                <span>Secure</span>
              </div>
            </div>

            {/* Mobile menu button */}
            <button onClick={() => setMobileOpen(!mobileOpen)}
              className="md:hidden p-2 text-slate-400 hover:text-white">
              {mobileOpen ? <X size={20} /> : <Menu size={20} />}
            </button>
          </div>
        </div>

        {/* Mobile nav */}
        {mobileOpen && (
          <div className="md:hidden border-t border-slate-700/50 py-2 px-4"
               style={{ background: 'rgba(8, 15, 30, 0.98)' }}>
            {navItems.map(({ path, label, icon: Icon }) => {
              const active = location.pathname === path;
              return (
                <Link key={path} to={path}
                  onClick={() => setMobileOpen(false)}
                  className={`flex items-center gap-2 px-3 py-2.5 rounded-md text-sm font-medium my-0.5 transition-all ${
                    active ? 'text-cyan-400 bg-cyan-400/10' : 'text-slate-400'
                  }`}>
                  <Icon size={15} />
                  {label}
                </Link>
              );
            })}
          </div>
        )}
      </nav>

      {/* Main content */}
      <main className="pt-16 min-h-screen">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
          {children}
        </div>
      </main>

      {/* Footer */}
      <footer className="border-t border-slate-800 py-6 text-center text-slate-600 text-xs">
        <div className="flex items-center justify-center gap-2">
          <Zap size={12} className="text-cyan-700" />
          <span>Password Security Intelligence Platform — Built with Spring Boot + React</span>
          <Zap size={12} className="text-cyan-700" />
        </div>
      </footer>
    </div>
  );
}
