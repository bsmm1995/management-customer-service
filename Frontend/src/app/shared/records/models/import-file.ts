export const IMPORT_FORMATS = ['.xlsx', '.csv'];

const extensionOf = (file: File) => file.name.slice(file.name.lastIndexOf('.')).toLowerCase();

export const isImportable = (file: File) => IMPORT_FORMATS.includes(extensionOf(file));

/** The rows of a CSV file or of the first sheet of a workbook, with the header first and without blank rows. */
export async function readRows(file: File, limit: number): Promise<string[][]> {
  const rows = extensionOf(file) === '.csv' ? await readCsv(file) : await readWorkbook(file);
  return rows.filter((row) => row.some(Boolean)).slice(0, limit);
}

async function readCsv(file: File): Promise<string[][]> {
  const { default: csv } = await import('papaparse');
  const { data, errors } = csv.parse<string[]>(await file.text(), { skipEmptyLines: 'greedy' });
  if (errors.some(({ type }) => type !== 'Delimiter')) throw new Error('Malformed CSV file');
  return data;
}

/** The variant without workers respects the content security policy of the site. */
async function readWorkbook(file: File): Promise<string[][]> {
  const { readSheet } = await import('read-excel-file/universal-single-thread');
  const rows = await readSheet(await file.arrayBuffer());
  return rows.map((row) => row.map((cell) => String(cell ?? '').trim()));
}
