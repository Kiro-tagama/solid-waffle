import mongoose from 'mongoose';
import { UserService } from '../services/userService';
import User from '../models/User';

describe('UserService', () => {
    let userService: UserService;

    beforeAll(async () => {
        await mongoose.connect(process.env.MONGODB_TEST_URI || 'mongodb://localhost:27017/user-service-test');
        userService = new UserService();
    });

    afterAll(async () => {
        await mongoose.connection.dropDatabase();
        await mongoose.connection.close();
    });

    beforeEach(async () => {
        await User.deleteMany({});
    });

    describe('findOrCreateUser', () => {
        it('should create a new user when user does not exist', async () => {
            const mockProfile = {
                id: '123',
                displayName: 'Test User',
                emails: [{ value: 'test@example.com' }],
                photos: [{ value: 'https://example.com/photo.jpg' }]
            };

            const user = await userService.findOrCreateUser(mockProfile);

            expect(user).toBeDefined();
            expect(user.email).toBe('test@example.com');
            expect(user.name).toBe('Test User');
            expect(user.provider).toBe('google');
            expect(user.providerId).toBe('123');
            expect(user.picture).toBe('https://example.com/photo.jpg');
        });

        it('should return existing user when user already exists', async () => {
            const mockProfile = {
                id: '123',
                displayName: 'Test User',
                emails: [{ value: 'test@example.com' }]
            };

            // Create user first
            await userService.findOrCreateUser(mockProfile);

            // Try to create the same user again
            const user = await userService.findOrCreateUser(mockProfile);

            expect(user).toBeDefined();
            expect(user.email).toBe('test@example.com');
            expect(user.provider).toBe('google');

            // Verify only one user exists
            const count = await User.countDocuments();
            expect(count).toBe(1);
        });
    });

    describe('createLocalUser', () => {
        it('should create a new local user', async () => {
            const userData = {
                email: 'local@example.com',
                name: 'Local User',
                password: 'hashedPassword123'
            };

            const user = await userService.createLocalUser(userData);

            expect(user).toBeDefined();
            expect(user.email).toBe('local@example.com');
            expect(user.name).toBe('Local User');
            expect(user.provider).toBe('local');
        });

        it('should throw error when email already exists', async () => {
            const userData = {
                email: 'local@example.com',
                name: 'Local User',
                password: 'hashedPassword123'
            };

            await userService.createLocalUser(userData);

            await expect(userService.createLocalUser(userData))
                .rejects
                .toThrow('User already exists');
        });
    });

    describe('getUserById', () => {
        it('should return user when user exists', async () => {
            const mockProfile = {
                id: '123',
                displayName: 'Test User',
                emails: [{ value: 'test@example.com' }]
            };

            const createdUser = await userService.findOrCreateUser(mockProfile);
            const foundUser = await userService.getUserById(createdUser._id);

            expect(foundUser).toBeDefined();
            expect(foundUser?.email).toBe('test@example.com');
        });

        it('should return null when user does not exist', async () => {
            const nonExistentId = new mongoose.Types.ObjectId();
            const user = await userService.getUserById(nonExistentId.toString());

            expect(user).toBeNull();
        });
    });

    describe('getUserByEmail', () => {
        it('should return user when user exists', async () => {
            const mockProfile = {
                id: '123',
                displayName: 'Test User',
                emails: [{ value: 'test@example.com' }]
            };

            await userService.findOrCreateUser(mockProfile);
            const user = await userService.getUserByEmail('test@example.com');

            expect(user).toBeDefined();
            expect(user?.email).toBe('test@example.com');
        });

        it('should return null when user does not exist', async () => {
            const user = await userService.getUserByEmail('nonexistent@example.com');

            expect(user).toBeNull();
        });
    });
}); 