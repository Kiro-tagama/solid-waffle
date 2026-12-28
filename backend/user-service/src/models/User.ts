import mongoose, { Document } from 'mongoose';

export interface IUser extends Document {
    name: string;
    email: string;
    password?: string;
    provider: string;
    providerId?: string;
    picture?: string;
    createdAt: Date;
}

const UserSchema = new mongoose.Schema({
    name: {
        type: String,
        required: true
    },
    email: {
        type: String,
        required: true,
        unique: true
    },
    password: {
        type: String,
        required: function (this: IUser) {
            return this.provider === 'local';
        }
    },
    provider: {
        type: String,
        required: true,
        enum: ['local', 'google', 'github']
    },
    providerId: {
        type: String,
        sparse: true
    },
    picture: {
        type: String
    },
    createdAt: {
        type: Date,
        default: Date.now
    }
});

// Índices para melhorar performance
UserSchema.index({ email: 1 });
UserSchema.index({ providerId: 1 });
UserSchema.index({ provider: 1 });

export default mongoose.model<IUser>('User', UserSchema);
