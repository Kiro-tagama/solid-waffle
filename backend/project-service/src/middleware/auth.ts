import { NextFunction, Request, Response } from 'express';
import jwt from 'jsonwebtoken';
import { getJwtSecret } from '../config/jwt';

export interface AuthenticatedRequest extends Request {
  user?: { id: string; email?: string };
}

export function authMiddleware(req: AuthenticatedRequest, res: Response, next: NextFunction): void {
  const authHeader = req.headers.authorization;
  const [scheme, token] = authHeader?.split(' ') ?? [];
  if (scheme !== 'Bearer' || !token) {
    res.status(401).json({ message: 'Token não fornecido' });
    return;
  }
  try {
    const decoded = jwt.verify(token, getJwtSecret(), { algorithms: ['HS256'] }) as jwt.JwtPayload;
    const identity = decoded.userId ?? decoded.id;
    if (typeof identity !== 'string' || identity.length === 0) {
      res.status(401).json({ message: 'Token inválido' });
      return;
    }
    req.user = { id: identity, ...(typeof decoded.email === 'string' ? { email: decoded.email } : {}) };
    next();
  } catch {
    res.status(401).json({ message: 'Token inválido' });
  }
}
