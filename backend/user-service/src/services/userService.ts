import User, { IUser } from '../models/User';

export class UserService {
    async findOrCreateUser(profile: any): Promise<IUser> {
        const email = profile.emails?.[0]?.value;
        if (!email) {
            throw new Error('Email is required');
        }

        let user = await User.findOne({
            $or: [
                { email },
                { providerId: profile.id }
            ]
        });

        if (!user) {
            user = await User.create({
                email,
                name: profile.displayName,
                provider: 'google',
                providerId: profile.id,
                picture: profile.photos?.[0]?.value
            });
        } else if (!user.providerId) {
            // Atualiza usuário existente com informações do provider
            user.provider = 'google';
            user.providerId = profile.id;
            user.picture = profile.photos?.[0]?.value;
            await user.save();
        }

        return user;
    }

    async createLocalUser(userData: { email: string; name: string; password: string }): Promise<IUser> {
        const existingUser = await User.findOne({ email: userData.email });
        if (existingUser) {
            throw new Error('User already exists');
        }

        return User.create({
            ...userData,
            provider: 'local'
        });
    }

    async getUserById(id: string): Promise<IUser | null> {
        return User.findById(id);
    }

    async getUserByEmail(email: string): Promise<IUser | null> {
        return User.findOne({ email });
    }

    async deleteUser(id: string): Promise<void> {
        await User.findByIdAndDelete(id);
    }
} 