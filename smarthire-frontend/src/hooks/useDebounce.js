import { useEffect, useState } from 'react';

/**
 * Delays updating the returned value until the user stops typing for delayMs.
 * Prevents firing redundant search API calls on every keystroke.
 */
export function useDebounce(value, delayMs = 350) {
  const [debouncedValue, setDebouncedValue] = useState(value);

  useEffect(() => {
    const timer = setTimeout(() => setDebouncedValue(value), delayMs);
    return () => clearTimeout(timer);
  }, [value, delayMs]);

  return debouncedValue;
}
