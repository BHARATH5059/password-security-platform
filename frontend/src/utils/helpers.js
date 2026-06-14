/**
 * Frontend utility functions for password security platform
 */

/**
 * Returns Tailwind colour tokens based on strength label
 */
export function getStrengthColor(strength) {
  const map = {
    'Very Weak': { text: 'text-red-400',    bg: 'bg-red-400/10',    border: 'border-red-400/20'    },
    'Weak':      { text: 'text-orange-400', bg: 'bg-orange-400/10', border: 'border-orange-400/20' },
    'Fair':      { text: 'text-yellow-400', bg: 'bg-yellow-400/10', border: 'border-yellow-400/20' },
    'Good':      { text: 'text-lime-400',   bg: 'bg-lime-400/10',   border: 'border-lime-400/20'   },
    'Strong':    { text: 'text-green-400',  bg: 'bg-green-400/10',  border: 'border-green-400/20'  },
    'Very Strong':{ text: 'text-cyan-400',  bg: 'bg-cyan-400/10',   border: 'border-cyan-400/20'   },
  };
  return map[strength] || map['Weak'];
}

/**
 * Returns a hex colour for canvas/chart usage
 */
export function getStrengthHex(strength) {
  const map = {
    'Very Weak':  '#ef4444',
    'Weak':       '#f97316',
    'Fair':       '#eab308',
    'Good':       '#84cc16',
    'Strong':     '#22c55e',
    'Very Strong':'#00d4ff',
  };
  return map[strength] || '#94a3b8';
}

/**
 * Format large numbers for display (e.g. 247022 → "247,022")
 */
export function formatNumber(n) {
  if (n == null) return '—';
  return Number(n).toLocaleString();
}

/**
 * Truncate a string for display
 */
export function truncate(str, maxLen = 40) {
  if (!str) return '';
  return str.length > maxLen ? str.substring(0, maxLen) + '…' : str;
}

/**
 * Copy text to clipboard; returns promise resolving to success bool
 */
export async function copyToClipboard(text) {
  try {
    await navigator.clipboard.writeText(text);
    return true;
  } catch {
    // Fallback for older browsers
    try {
      const el = document.createElement('textarea');
      el.value = text;
      el.style.position = 'fixed';
      el.style.opacity = '0';
      document.body.appendChild(el);
      el.select();
      document.execCommand('copy');
      document.body.removeChild(el);
      return true;
    } catch {
      return false;
    }
  }
}

/**
 * Debounce a function
 */
export function debounce(fn, delay) {
  let timer;
  return (...args) => {
    clearTimeout(timer);
    timer = setTimeout(() => fn(...args), delay);
  };
}

/**
 * Entropy quality label for display
 */
export function entropyLabel(bits) {
  if (bits < 28)  return { label: 'Very Weak',  color: '#ef4444' };
  if (bits < 36)  return { label: 'Weak',        color: '#f97316' };
  if (bits < 60)  return { label: 'Moderate',    color: '#eab308' };
  if (bits < 80)  return { label: 'Strong',      color: '#22c55e' };
  if (bits < 100) return { label: 'Very Strong', color: '#00d4ff' };
  return                  { label: 'Extreme',    color: '#bf00ff' };
}
