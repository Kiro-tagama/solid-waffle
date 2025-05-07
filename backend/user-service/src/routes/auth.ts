import { Router } from 'express';
import passport from 'passport';
import jwt from 'jsonwebtoken';
import { register, login, deleteUser, getProfile } from '../controllers/authController';
import { authenticateJWT } from '../middleware/auth';
import { IUser } from '../models/User';

const router = Router();

// Rotas locais
router.post('/register', register);
router.post('/login', login);

// Rotas protegidas
router.get('/profile', authenticateJWT, getProfile);
router.delete('/user', authenticateJWT, deleteUser);

// Rotas OAuth
router.get('/google',
    passport.authenticate('google', { scope: ['profile', 'email'] })
);

router.get('/google/callback',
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