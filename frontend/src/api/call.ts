import { TIMEOUT_REQUEST } from '../timing';
import type { CallFailure } from './types';

const isFailure = (error: unknown): error is CallFailure =>
    !!error && typeof error === 'object' && 'kind' in error && ['problem', 'server', 'failed', 'timeout', 'ended'].includes(String((error as CallFailure).kind));

export async function call<T>(work: () => Promise<T>): Promise<T> {
    let timer: ReturnType<typeof setTimeout> | undefined;
    const late = new Promise<never>((_, reject) => {
        timer = setTimeout(() => reject({ kind: 'timeout' } satisfies CallFailure), TIMEOUT_REQUEST);
    });
    try {
        return await Promise.race([work(), late]);
    } catch (error) {
        throw isFailure(error) ? error : ({ kind: 'server' } satisfies CallFailure);
    } finally {
        clearTimeout(timer);
    }
}
