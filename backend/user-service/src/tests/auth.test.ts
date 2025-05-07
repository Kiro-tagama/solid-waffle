import request from 'supertest';
import mongoose from 'mongoose';
import app from '../app';
import User from '../models/User';
import bcrypt from 'bcrypt';

describe('Auth Routes', () => {
    beforeAll(async () => {
        await mongoose.connect(process.env.MONGODB_TEST_URI || 'mongodb://localhost:27017/user-service-test');
    });

    afterAll(async () => {
        await mongoose.connection.dropDatabase();
        await mongoose.connection.close();
    });

    beforeEach(async () => {
        await User.deleteMany({});
    });

    describe('POST /auth/register', () => {
        it('should register a new user', async () => {
            const userData = {
                email: 'test@example.com',
                name: 'Test User',
                password: 'password123'
            };

            const response = await request(app)
                .post('/auth/register')
                .send(userData);

            expect(response.status).toBe(201);
            expect(response.body.token).toBeDefined();
            expect(response.body.user).toBeDefined();
            expect(response.body.user.email).toBe(userData.email);
            expect(response.body.user.name).toBe(userData.name);
            expect(response.body.user.provider).toBe('local');
        });

        it('should not register user with existing email', async () => {
            const userData = {
                email: 'test@example.com',
                name: 'Test User',
                password: 'password123'
            };

            await request(app)
                .post('/auth/register')
                .send(userData);

            const response = await request(app)
                .post('/auth/register')
                .send(userData);

            expect(response.status).toBe(409);
            expect(response.body.message).toBe('User already exists');
        });
    });

    describe('POST /auth/login', () => {
        beforeEach(async () => {
            const hashedPassword = await bcrypt.hash('password123', 10);
            await User.create({
                email: 'test@example.com',
                name: 'Test User',
                password: hashedPassword,
                provider: 'local'
            });
        });

        it('should login with valid credentials', async () => {
            const response = await request(app)
                .post('/auth/login')
                .send({
                    email: 'test@example.com',
                    password: 'password123'
                });

            expect(response.status).toBe(200);
            expect(response.body.token).toBeDefined();
            expect(response.body.user).toBeDefined();
            expect(response.body.user.email).toBe('test@example.com');
        });

        it('should not login with invalid password', async () => {
            const response = await request(app)
                .post('/auth/login')
                .send({
                    email: 'test@example.com',
                    password: 'wrongpassword'
                });

            expect(response.status).toBe(401);
            expect(response.body.message).toBe('Invalid credentials');
        });
    });

    describe('GET /auth/profile', () => {
        let token: string;

        beforeEach(async () => {
            const hashedPassword = await bcrypt.hash('password123', 10);
            const user = await User.create({
                email: 'test@example.com',
                name: 'Test User',
                password: hashedPassword,
                provider: 'local'
            });

            const loginResponse = await request(app)
                .post('/auth/login')
                .send({
                    email: 'test@example.com',
                    password: 'password123'
                });

            token = loginResponse.body.token;
        });

        it('should get user profile with valid token', async () => {
            const response = await request(app)
                .get('/auth/profile')
                .set('Authorization', `Bearer ${token}`);

            expect(response.status).toBe(200);
            expect(response.body.email).toBe('test@example.com');
            expect(response.body.name).toBe('Test User');
        });

        it('should not get profile without token', async () => {
            const response = await request(app)
                .get('/auth/profile');

            expect(response.status).toBe(401);
            expect(response.body.message).toBe('No token provided');
        });
    });

    describe('DELETE /auth/user', () => {
        let token: string;

        beforeEach(async () => {
            const hashedPassword = await bcrypt.hash('password123', 10);
            const user = await User.create({
                email: 'test@example.com',
                name: 'Test User',
                password: hashedPassword,
                provider: 'local'
            });

            const loginResponse = await request(app)
                .post('/auth/login')
                .send({
                    email: 'test@example.com',
                    password: 'password123'
                });

            token = loginResponse.body.token;
        });

        it('should delete user with valid token', async () => {
            const response = await request(app)
                .delete('/auth/user')
                .set('Authorization', `Bearer ${token}`);

            expect(response.status).toBe(204);

            const user = await User.findOne({ email: 'test@example.com' });
            expect(user).toBeNull();
        });

        it('should not delete user without token', async () => {
            const response = await request(app)
                .delete('/auth/user');

            expect(response.status).toBe(401);
            expect(response.body.message).toBe('No token provided');
        });
    });
}); 