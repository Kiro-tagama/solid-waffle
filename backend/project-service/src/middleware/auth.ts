import { NextFunction, Request, Response } from 'express';
import jwt from 'jsonwebtoken';

export interface AuthRequest extends Request {
    user: {
        id: string;
        email?: string;
    };
}

type TokenPayload = {
    id?: string;
    userId?: string;
    email?: string;
};

export const authMiddleware = (req: Request, res: Response, next: NextFunction) => {
    const [scheme, token] = (req.headers.authorization || '').split(' ');
    if (scheme?.toLowerCase() !== 'bearer' || !token) {
        return res.status(401).json({ message: 'Token não fornecido' });
    }

    try {
        const decoded = jwt.verify(token, process.env.JWT_SECRET || 'your-secret-key') as TokenPayload;
        const userId = decoded.userId || decoded.id;
        if (!userId) {
            return res.status(401).json({ message: 'Token inválido' });
        }

        (req as AuthRequest).user = { id: userId, email: decoded.email };
        next();
    } catch {
        return res.status(401).json({ message: 'Token inválido' });
    }
};
