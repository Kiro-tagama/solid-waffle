import mongoose, { Schema } from 'mongoose';

const UserReferenceSchema = new Schema(
    { name: String, email: String },
    { collection: 'users', strict: false }
);

if (!mongoose.models.User) {
    mongoose.model('User', UserReferenceSchema);
}
