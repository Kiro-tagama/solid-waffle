const DEVELOPMENT_SECRET_PREFIX = 'development-only-';

export function getJwtSecret(): string {
    const secret = process.env.JWT_SECRET?.trim();
    if (!secret) throw new Error('JWT_SECRET must be configured');
    if (process.env.NODE_ENV === 'production' && (
        secret.length < 32 ||
        secret.startsWith(DEVELOPMENT_SECRET_PREFIX) ||
        secret.startsWith('your-')
    )) {
        throw new Error('JWT_SECRET must be a production secret with at least 32 characters');
    }
    return secret;
}
