import { NextFunction, Request, Response, Router } from 'express';
import passport from 'passport';
import jwt from 'jsonwebtoken';
import { register, login, deleteUser, getProfile } from '../controllers/authController';
import { authenticateJWT } from '../middleware/auth';
import { IUser } from '../models/User';

const router = Router();

const requireGoogleOAuth = (_req: Request, res: Response, next: NextFunction) => {
    if (!process.env.GOOGLE_CLIENT_ID || !process.env.GOOGLE_CLIENT_SECRET) {
        return res.status(503).json({ message: 'Google OAuth is not configured' });
    }
    next();
};

// Rotas locais
router.post('/register', register);
router.post('/login', login);

// Rotas protegidas
router.get('/profile', authenticateJWT, getProfile);
router.delete('/user', authenticateJWT, deleteUser);

// Rotas OAuth
router.get('/google',
    requireGoogleOAuth,
    passport.authenticate('google', { scope: ['profile', 'email'] })
);

router.get('/google/callback',
    requireGoogleOAuth,
    passport.authenticate('google', { session: false }),
    (req, res) => {
        if (!req.user) {
            return res.status(401).json({ message: 'Authentication failed' });
        }

        const user = req.user as IUser;
        const token = jwt.sign(
            { userId: user._id },
            process.env.JWT_SECRET || 'your-secret-key',
            { expiresIn: '24h' }
        );
        res.json({ token, user });
    }
);

export default router;
