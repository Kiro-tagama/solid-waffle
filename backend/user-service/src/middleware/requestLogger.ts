import { randomUUID } from 'crypto';
import { appendFileSync, mkdirSync } from 'fs';
import { basename, join } from 'path';
import { EOL } from 'os';
import { NextFunction, Request, Response } from 'express';

const SENSITIVE_KEY = /password|token|secret|authorization|cookie|credential|api[-_]?key|refresh/i;
const MAX_LOG_BYTES = 16_000;

function redact(value: unknown): unknown {
    if (Array.isArray(value)) return value.map(redact);
    if (value && typeof value === 'object') {
        const plain = JSON.parse(JSON.stringify(value)) as Record<string, unknown>;
        return Object.fromEntries(Object.entries(plain).map(([key, entry]) => [
            key,
            SENSITIVE_KEY.test(key) ? '[REDACTED]' : redact(entry)
        ]));
    }
    if (typeof value === 'string' && value.length > 2048) return `${value.slice(0, 2048)}…[truncated]`;
    return value;
}

function bounded(value: unknown): unknown {
    if (value === undefined) return undefined;
    try {
        const safe = redact(value);
        const serialized = JSON.stringify(safe);
        if (serialized.length <= MAX_LOG_BYTES) return safe;
        return { truncated: true, preview: serialized.slice(0, MAX_LOG_BYTES) };
    } catch {
        return '[unserializable]';
    }
}

function safeUrl(originalUrl: string): string {
    try {
        const url = new URL(originalUrl, 'http://local');
        for (const key of [...url.searchParams.keys()]) {
            if (SENSITIVE_KEY.test(key)) url.searchParams.set(key, '[REDACTED]');
        }
        return `${url.pathname}${url.search}`;
    } catch {
        return '[invalid-url]';
    }
}

export function requestLogger(req: Request, res: Response, next: NextFunction): void {
    const suppliedId = req.get('x-request-id');
    const requestId = suppliedId && /^[\w.-]{1,100}$/.test(suppliedId) ? suppliedId : randomUUID();
    const startedAt = Date.now();
    let responseBody: unknown;

    res.locals.requestId = requestId;
    res.setHeader('x-request-id', requestId);
    const originalJson = res.json.bind(res);
    res.json = ((body: unknown) => {
        responseBody = body;
        return originalJson(body);
    }) as Response['json'];

    const originalSend = res.send.bind(res);
    res.send = ((body?: unknown) => {
        if (responseBody === undefined) responseBody = body;
        return originalSend(body as never);
    }) as Response['send'];

    res.once('finish', () => {
        const entry = {
            event: 'api_http',
            timestamp: new Date().toISOString(),
            requestId,
            method: req.method,
            url: safeUrl(req.originalUrl),
            status: res.statusCode,
            durationMs: Date.now() - startedAt,
            request: bounded(req.body),
            response: bounded(responseBody)
        };
        writePhysicalLog(entry);
    });

    next();
}

function writePhysicalLog(entry: Record<string, unknown>): void {
    const logDirectory = process.env.API_LOG_DIR || join(process.cwd(), 'logs');
    const serviceName = basename(process.cwd()).replace(/[^a-z0-9_-]/gi, '-');
    const line = `${JSON.stringify(entry)}${EOL}`;
    try {
        mkdirSync(logDirectory, { recursive: true });
        appendFileSync(join(logDirectory, `api-${serviceName}.jsonl`), line, { encoding: 'utf8', flag: 'a' });
    } catch (error) {
        console.error('Failed to write API request log', error);
    }
    console.log(line.trimEnd());
}
