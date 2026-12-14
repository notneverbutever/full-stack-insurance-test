/** Page shape of every list in the API contract (§1). `page` is zero-based; size is fixed at 10 (D14). */
export interface Page<T> {
  items: T[];
  page: number;
  size: number;
  totalItems: number;
  totalPages: number;
}
