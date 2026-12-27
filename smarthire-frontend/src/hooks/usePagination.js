import { useCallback, useState } from 'react';

export function usePagination(initialSize = 10) {
  const [page, setPage] = useState(0);
  const [size] = useState(initialSize);

  const resetPage = useCallback(() => setPage(0), []);

  return { page, size, setPage, resetPage };
}
