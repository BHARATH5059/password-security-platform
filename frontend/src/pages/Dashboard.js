import React, { useState, useEffect } from 'react';
import {
  PieChart, Pie, Cell, BarChart, Bar, XAxis, YAxis, CartesianGrid,
  Tooltip, ResponsiveContainer, LineChart, Line, Legend
} from 'recharts';
import { BarChart2, RefreshCw, Loader, Shield, AlertTriangle, TrendingUp } from 'lucide-react';
import { passwordApi } from '../api/client';

const STRENGTH_COLORS = {
  'Very Weak': '#ef4444',
  'Weak': '#f97316',
  'Fair': '#eab308',
  'Good': '#84cc16',
  'Strong': '#22c55e',
  'Very Strong': '#00d4ff',
};

const PIE_COLORS = ['#ef4444', '#f97316', '#eab308', '#84cc16', '#22c55e', '#00d4ff'];

function StatCard({ label, value, sub, color = '#00d4ff', icon: Icon }) {
  return (
    <div className="neon-card rounded-xl p-5">
      <div className="flex items-start justify-between">
        <div>
          <div className="text-xs text-slate-500 uppercase tracking-wide mb-1">{label}</div>
          <div className="text-3xl font-bold font-mono" style={{ color }}>{value}</div>
          {sub && <div className="text-xs text-slate-500 mt-1">{sub}</div>}
        </div>
        {Icon && (
          <div className="w-9 h-9 rounded-lg flex items-center justify-center"
            style={{ background: `${color}15`, border: `1px solid ${color}25` }}>
            <Icon size={16} style={{ color }} />
          </div>
        )}
      </div>
    </div>
  );
}

const CustomTooltip = ({ active, payload, label }) => {
  if (active && payload && payload.length) {
    return (
      <div className="neon-card rounded-lg p-3 text-xs border-cyan-400/20">
        <div className="text-slate-400 mb-1">{label}</div>
        {payload.map((p, i) => (
          <div key={i} style={{ color: p.color || '#00d4ff' }}>
            {p.name}: <span className="font-mono font-bold">{p.value}</span>
          </div>
        ))}
      </div>
    );
  }
  return null;
};

// Sample/fallback data
const SAMPLE_STRENGTH = [
  { name: 'Very Weak', value: 12 },
  { name: 'Weak', value: 18 },
  { name: 'Fair', value: 24 },
  { name: 'Good', value: 20 },
  { name: 'Strong', value: 16 },
  { name: 'Very Strong', value: 10 },
];

const SAMPLE_ENTROPY = [
  { range: '0-10 bits', count: 8 },
  { range: '10-20 bits', count: 14 },
  { range: '20-40 bits', count: 22 },
  { range: '40-60 bits', count: 28 },
  { range: '60-80 bits', count: 18 },
  { range: '80+ bits', count: 10 },
];

const SAMPLE_TREND = [
  { day: 'Mon', analyses: 12 },
  { day: 'Tue', analyses: 19 },
  { day: 'Wed', analyses: 14 },
  { day: 'Thu', analyses: 26 },
  { day: 'Fri', analyses: 22 },
  { day: 'Sat', analyses: 9 },
  { day: 'Sun', analyses: 11 },
];

export default function Dashboard() {
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const loadDashboard = async () => {
    setLoading(true);
    setError('');
    try {
      const res = await passwordApi.getDashboard();
      setData(res.data);
    } catch (e) {
      setError('Could not load dashboard data. Showing sample data.');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { loadDashboard(); }, []);

  const strengthData = data?.strengthDistribution?.length ? data.strengthDistribution : SAMPLE_STRENGTH;
  const entropyData = data?.entropyDistribution?.length ? data.entropyDistribution : SAMPLE_ENTROPY;
  const trendData = data?.recentTrend?.length ? data.recentTrend : SAMPLE_TREND;

  return (
    <div className="space-y-8 animate-fadeIn">
      <div className="flex items-center justify-between">
        <div>
          <div className="flex items-center gap-2 mb-1">
            <BarChart2 size={20} className="text-purple-400" />
            <h1 className="text-2xl font-bold text-white">Analytics Dashboard</h1>
          </div>
          <p className="text-slate-500 text-sm">Aggregate password security insights</p>
        </div>
        <button onClick={loadDashboard} disabled={loading}
          className="btn-ghost flex items-center gap-2 text-sm">
          {loading ? <Loader size={13} className="animate-spin" /> : <RefreshCw size={13} />}
          Refresh
        </button>
      </div>

      {error && (
        <div className="flex items-center gap-2 text-yellow-400 text-sm p-3 rounded-lg
             bg-yellow-400/10 border border-yellow-400/20">
          <AlertTriangle size={14} />
          {error}
        </div>
      )}

      {/* Stat cards */}
      <div className="grid grid-cols-2 lg:grid-cols-4 gap-4">
        <StatCard label="Total Analyses" value={data?.totalAnalyses ?? '—'} icon={Shield} color="#00d4ff" />
        <StatCard label="Avg Strength Score" value={data?.averageScore ?? '—'}
          sub="out of 100" icon={TrendingUp} color="#22c55e" />
        <StatCard label="Weak Passwords" value={data ? `${data.weakPasswordPercentage}%` : '—'}
          sub={`${data?.weakPasswordCount ?? '—'} total`} icon={AlertTriangle} color="#ef4444" />
        <StatCard label="Compromised" value={data?.compromisedCount ?? '—'}
          sub="breach detections" color="#f97316" />
      </div>

      {/* Charts row 1 */}
      <div className="grid lg:grid-cols-2 gap-6">
        {/* Strength pie */}
        <div className="neon-card rounded-xl p-6">
          <h3 className="text-sm font-semibold text-slate-300 mb-5">Strength Distribution</h3>
          <ResponsiveContainer width="100%" height={260}>
            <PieChart>
              <Pie data={strengthData} cx="50%" cy="50%" outerRadius={90}
                dataKey="value" nameKey="name" paddingAngle={2}>
                {strengthData.map((entry, i) => (
                  <Cell key={i} fill={STRENGTH_COLORS[entry.name] || PIE_COLORS[i % PIE_COLORS.length]} />
                ))}
              </Pie>
              <Tooltip content={<CustomTooltip />} />
              <Legend formatter={(v) => <span style={{ color: '#94a3b8', fontSize: 11 }}>{v}</span>} />
            </PieChart>
          </ResponsiveContainer>
        </div>

        {/* Entropy bar */}
        <div className="neon-card rounded-xl p-6">
          <h3 className="text-sm font-semibold text-slate-300 mb-5">Entropy Distribution</h3>
          <ResponsiveContainer width="100%" height={260}>
            <BarChart data={entropyData} margin={{ left: -10 }}>
              <CartesianGrid strokeDasharray="3 3" stroke="#1e293b" />
              <XAxis dataKey="range" tick={{ fill: '#64748b', fontSize: 10 }} tickLine={false} />
              <YAxis tick={{ fill: '#64748b', fontSize: 10 }} tickLine={false} axisLine={false} />
              <Tooltip content={<CustomTooltip />} cursor={{ fill: 'rgba(0,212,255,0.05)' }} />
              <Bar dataKey="count" name="Count" fill="#0ea5e9" radius={[4,4,0,0]}>
                {entropyData.map((_, i) => (
                  <Cell key={i} fill={`hsl(${190 + i * 15}, 80%, ${45 + i * 3}%)`} />
                ))}
              </Bar>
            </BarChart>
          </ResponsiveContainer>
        </div>
      </div>

      {/* Trend line */}
      <div className="neon-card rounded-xl p-6">
        <h3 className="text-sm font-semibold text-slate-300 mb-5">Weekly Analysis Trend</h3>
        <ResponsiveContainer width="100%" height={200}>
          <LineChart data={trendData}>
            <CartesianGrid strokeDasharray="3 3" stroke="#1e293b" />
            <XAxis dataKey="day" tick={{ fill: '#64748b', fontSize: 11 }} tickLine={false} />
            <YAxis tick={{ fill: '#64748b', fontSize: 11 }} tickLine={false} axisLine={false} />
            <Tooltip content={<CustomTooltip />} />
            <Line type="monotone" dataKey="analyses" name="Analyses"
              stroke="#00d4ff" strokeWidth={2} dot={{ fill: '#00d4ff', r: 4 }}
              activeDot={{ r: 6, fill: '#00d4ff', boxShadow: '0 0 8px #00d4ff' }} />
          </LineChart>
        </ResponsiveContainer>
      </div>
    </div>
  );
}
