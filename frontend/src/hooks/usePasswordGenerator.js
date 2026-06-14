import { useState, useCallback } from 'react';
import { passwordApi } from '../api/client';

const DEFAULT_OPTIONS = {
  length: 16,
  includeUppercase: true,
  includeLowercase: true,
  includeDigits: true,
  includeSymbols: true,
  count: 5,
};

export function usePasswordGenerator() {
  const [options, setOptions] = useState(DEFAULT_OPTIONS);
  const [result, setResult] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  const generate = useCallback(async (overrides = {}) => {
    const finalOptions = { ...options, ...overrides };
    setLoading(true);
    setError('');
    try {
      const res = await passwordApi.generate(finalOptions);
      setResult(res.data);
    } catch (e) {
      setError(e.message);
    } finally {
      setLoading(false);
    }
  }, [options]);

  const updateOption = useCallback((key, value) => {
    setOptions(prev => ({ ...prev, [key]: value }));
  }, []);

  const resetOptions = useCallback(() => {
    setOptions(DEFAULT_OPTIONS);
    setResult(null);
    setError('');
  }, []);

  return {
    options,
    result,
    loading,
    error,
    generate,
    updateOption,
    resetOptions,
  };
}
