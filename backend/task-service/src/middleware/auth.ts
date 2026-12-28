import { Request, Response, NextFunction } from 'express';
import jwt from 'jsonwebtoken';
import { getJwtSecret } from '../config/jwt';

interface AuthRequest extends Request {
    user?: {
        id: string;
        email?: string;
    };
}

export const authMiddleware = async (
    req: AuthRequest,
    res: Response,
    next: NextFunction
) => {
    try {
        const authorization = req.headers.authorization;
        const match = authorization?.match(/^Bearer\s+(\S+)$/i);
        const token = match?.[1];

        if (!token) {
            return res.status(401).json({ message: 'Token não fornecido' });
        }

        const decoded = jwt.verify(token, getJwtSecret(), { algorithms: ['HS256'] }) as {
            userId?: unknown;
            id?: unknown;
            email?: unknown;
        };

        const userId = typeof decoded.userId === 'string' ? decoded.userId : decoded.id;
        if (typeof userId !== 'string' || userId.length === 0) {
            return res.status(401).json({ message: 'Token inválido' });
        }

        req.user = {
            id: userId,
            ...(typeof decoded.email === 'string' ? { email: decoded.email } : {})
        };

        return next();
    } catch (error) {
        return res.status(401).json({ message: 'Token inválido' });
    }
};
