import { Request, Response, Router } from 'express';
import passport from 'passport';
import jwt from 'jsonwebtoken';
import { register, login, deleteUser, getProfile, updateProfile, listUsers } from '../controllers/authController';
import { authenticateJWT } from '../middleware/auth';
import { IUser } from '../models/User';

const router = Router();

// Rotas OAuth - Google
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

// Rotas locais
router.post('/register', register);
router.post('/login', login);

// Rotas protegidas
router.get('/profile', authenticateJWT, getProfile);
router.put('/profile', authenticateJWT, updateProfile);
router.delete('/user', authenticateJWT, deleteUser);

// Rota para listar usuários com filtro opcional no body
router.post('/users', authenticateJWT, async (req: Request, res: Response) => {
    try {
        const result = await listUsers(req, res as Response);
    } catch (error) {
        res.status(500).json({ message: 'Error listing users' });
    }
});

// Rota para listar perfis (mesma funcionalidade de listar usuários)
router.post('/profiles', authenticateJWT, async (req: Request, res: Response) => {
    try {
        const result = await listUsers(req, res as Response);
    } catch (error) {
        res.status(500).json({ message: 'Error listing profiles' });
    }
});

export default router;
