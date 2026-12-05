const known = new Map<string, string>();

export function rememberCodes(records: { id: string; code: string }[]): void {
    records.forEach((record) => known.set(record.id, record.code));
}

export const codeOf = (id: string | undefined): string | undefined => (id ? known.get(id) : undefined);
