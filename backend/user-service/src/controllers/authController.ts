import { Request, Response } from 'express';
import jwt from 'jsonwebtoken';
import bcrypt from 'bcrypt';
import { UserService } from '../services/userService';
import { AuthRequest } from '../middleware/auth';
import { getJwtSecret } from '../config/jwt';

const userService = new UserService();

export const register = async (req: Request, res: Response) => {
    try {
        const { email, name, password } = req.body;

        if (!email || !name || !password) {
            return res.status(400).json({ message: 'All fields are required' });
        }

        const hashedPassword = await bcrypt.hash(password, 10);
        const user = await userService.createLocalUser({
            email,
            name,
            password: hashedPassword
        });

        const token = jwt.sign(
            { userId: user._id },
            getJwtSecret(),
            { expiresIn: '24h', algorithm: 'HS256' }
        );

        res.status(201).json({
            token,
            user: {
                id: user._id,
                email: user.email,
                name: user.name,
                provider: user.provider
            }
        });
    } catch (error: any) {
        if (error.message === 'User already exists') {
            return res.status(409).json({ message: error.message });
        }
        res.status(500).json({ message: 'Error creating user' });
    }
};

export const login = async (req: Request, res: Response) => {
    try {
        const { email, password } = req.body;

        if (!email || !password) {
            return res.status(400).json({ message: 'Email and password are required' });
        }

        const user = await userService.getUserByEmail(email);

        if (!user || user.provider !== 'local') {
            return res.status(401).json({ message: 'Invalid credentials' });
        }

        const isValidPassword = await bcrypt.compare(password, user.password || '');

        if (!isValidPassword) {
            return res.status(401).json({ message: 'Invalid credentials' });
        }

        const token = jwt.sign(
            { userId: user._id },
            getJwtSecret(),
            { expiresIn: '24h', algorithm: 'HS256' }
        );

        res.json({
            token,
            user: {
                id: user._id,
                email: user.email,
                name: user.name,
                provider: user.provider
            }
        });
    } catch (error) {
        res.status(500).json({ message: 'Error during login' });
    }
};

export const deleteUser = async (req: AuthRequest, res: Response) => {
    try {
        if (!req.user) {
            return res.status(401).json({ message: 'Not authenticated' });
        }

        await userService.deleteUser(req.user._id);
        res.status(204).send();
    } catch (error) {
        res.status(500).json({ message: 'Error deleting user' });
    }
};

export const getProfile = async (req: AuthRequest, res: Response) => {
    try {
        if (!req.user) {
            return res.status(401).json({ message: 'Not authenticated' });
        }

        res.json({
            id: req.user._id,
            email: req.user.email,
            name: req.user.name,
            provider: req.user.provider
        });
    } catch (error) {
        res.status(500).json({ message: 'Error getting profile' });
    }
};

export const listUsers = async (req: Request, res: Response) => {
    try {
        const { filter } = req.body;

        if (filter && typeof filter !== 'object') {
            return res.status(400).json({ message: 'Filter must be an object' });
        }

        const users = await userService.listUsers(filter || undefined);

        res.json({
            count: users.length,
            users
        });
    } catch (error) {
        res.status(500).json({ message: 'Error listing users' });
    }
};
