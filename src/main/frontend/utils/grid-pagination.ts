const BASE_CELL_HEIGHT_PX = 208;
const ROW_GAP_ALLOWANCE_PX = 16;
// Only stops a cell from collapsing at the very smallest text sizes, the text
// size is what decides how tall a cell is
const MINIMUM_CELL_HEIGHT_PX = 32;

interface RowsPerPageOptions {
  viewportHeight: number;
  textSize: number;
}

export function getColumnCount(
  jobCount: number,
  maximumNumberOfColumns: number,
) {
  if (jobCount <= 0) {
    return 0;
  }

  const safeMaximumColumns = Number.isFinite(maximumNumberOfColumns)
    ? Math.max(1, Math.floor(maximumNumberOfColumns))
    : 1;

  return Math.min(jobCount, safeMaximumColumns);
}

/**
 * The shortest a cell may be at the given text size, in proportion to it, so that
 * smaller text gives smaller cells. Pagination uses it to work out how many rows
 * fit on a page; the scrolling layout uses it as the row height.
 */
export function getMinimumCellHeight(textSize: number) {
  const safeTextSize = Number.isFinite(textSize) ? Math.max(0.1, textSize) : 1;

  return Math.max(
    MINIMUM_CELL_HEIGHT_PX,
    Math.round(BASE_CELL_HEIGHT_PX * safeTextSize),
  );
}

export function getRowsPerPage({
  viewportHeight,
  textSize,
}: RowsPerPageOptions) {
  if (viewportHeight <= 0) {
    return 1;
  }

  const minimumCellHeight = getMinimumCellHeight(textSize);

  return Math.max(
    1,
    Math.floor(
      (viewportHeight + ROW_GAP_ALLOWANCE_PX) /
        (minimumCellHeight + ROW_GAP_ALLOWANCE_PX),
    ),
  );
}

/**
 * How many rows a page lays out. When every job fits on one page, only the rows
 * it needs, so that they share the whole screen; otherwise every page has the
 * same rows, so that cells are the same size on each page.
 */
export function getRowCount({
  jobCount,
  columns,
  rowsPerPage,
}: {
  jobCount: number;
  columns: number;
  rowsPerPage: number;
}) {
  const rowsNeeded = Math.ceil(jobCount / Math.max(1, columns));

  return Math.max(1, Math.min(rowsPerPage, rowsNeeded));
}

export function paginateItems<T>(
  items: T[],
  columns: number,
  rowsPerPage: number,
) {
  const pageSize = Math.max(1, columns * rowsPerPage);
  const pages: T[][] = [];

  for (let index = 0; index < items.length; index += pageSize) {
    pages.push(items.slice(index, index + pageSize));
  }

  return pages;
}
