import { useState, useCallback, useRef } from 'react';
import { passwordApi } from '../api/client';

/**
 * usePasswordAnalysis — manages analyze + breach check state together.
 * Debounces rapid successive calls.
 */
export function usePasswordAnalysis() {
  const [analysis, setAnalysis] = useState(null);
  const [breach, setBreach] = useState(null);
  const [loading, setLoading] = useState(false);
  const [breachLoading, setBreachLoading] = useState(false);
  const [error, setError] = useState('');
  const debounceRef = useRef(null);

  const analyze = useCallback(async (password) => {
    if (!password || password.length === 0) {
      setAnalysis(null);
      setError('');
      return;
    }

    // Clear previous debounce
    if (debounceRef.current) clearTimeout(debounceRef.current);

    debounceRef.current = setTimeout(async () => {
      setLoading(true);
      setError('');
      try {
        const res = await passwordApi.analyze(password);
        setAnalysis(res.data);
      } catch (e) {
        setError(e.message);
        setAnalysis(null);
      } finally {
        setLoading(false);
      }
    }, 300); // 300ms debounce
  }, []);

  const checkBreach = useCallback(async (password) => {
    if (!password) return;
    setBreachLoading(true);
    setBreach(null);
    try {
      const res = await passwordApi.checkBreach(password);
      setBreach(res.data);
    } catch (e) {
      setBreach({ error: e.message });
    } finally {
      setBreachLoading(false);
    }
  }, []);

  const reset = useCallback(() => {
    setAnalysis(null);
    setBreach(null);
    setError('');
    setLoading(false);
    setBreachLoading(false);
  }, []);

  return {
    analysis,
    breach,
    loading,
    breachLoading,
    error,
    analyze,
    checkBreach,
    reset,
  };
}
