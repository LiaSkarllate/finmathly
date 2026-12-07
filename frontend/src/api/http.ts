import { config } from '../config';
import { accessToken, expire, renewAccessToken, SessionEnded } from '../session/auth';
import type { CallFailure, Problem } from './types';

type Query = Record<string, string | number | null | undefined>;

interface Request {
    query?: Query;
    body?: unknown;
    headers?: Record<string, string>;
}

const ended: CallFailure = { kind: 'ended' };
const server: CallFailure = { kind: 'server' };
const failed: CallFailure = { kind: 'failed' };

const address = (path: string, query: Query = {}) => {
    const search = new URLSearchParams();
    for (const [key, value] of Object.entries(query)) if (value !== undefined && value !== null && value !== '') search.set(key, String(value));
    const text = search.toString();
    return `${config.apiUrl}${path}${text ? `?${text}` : ''}`;
};

const attempt = (method: string, path: string, token: string, { query, body, headers }: Request) =>
    fetch(address(path, query), {
        method,
        headers: {
            Accept: 'application/json, application/problem+json',
            Authorization: `Bearer ${token}`,
            ...(body === undefined ? {} : { 'Content-Type': 'application/json' }),
            ...headers,
        },
        body: body === undefined ? undefined : JSON.stringify(body),
    });

const asProblem = async (response: Response): Promise<CallFailure> => {
    if (response.status === 500) return failed;
    if (response.status > 500) return server;
    try {
        const problem = (await response.json()) as Problem;
        return typeof problem.type === 'string' ? { kind: 'problem', problem: { ...problem, status: response.status } } : server;
    } catch {
        return server;
    }
};

export async function send(method: string, path: string, request: Request = {}): Promise<Response> {
    try {
        let response = await attempt(method, path, await accessToken(), request);
        if (response.status === 401) response = await attempt(method, path, await renewAccessToken(), request);
        if (response.status === 401) expire();
        if (!response.ok) throw await asProblem(response);
        return response;
    } catch (error) {
        throw error instanceof SessionEnded ? ended : error;
    }
}

export async function read<T>(method: string, path: string, request: Request = {}): Promise<T> {
    return (await send(method, path, request)).json() as Promise<T>;
}
