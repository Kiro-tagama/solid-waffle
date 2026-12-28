import mongoose, { Schema } from 'mongoose';

const NotificationSchema = new Schema({
    recipientId: { type: Schema.Types.ObjectId, required: true, index: true },
    type: { type: String, enum: ['project_added', 'chat_message'], required: true },
    projectId: { type: Schema.Types.ObjectId, required: true },
    projectName: { type: String, required: true },
    message: { type: String, required: true },
    read: { type: Boolean, default: false },
    createdAt: { type: Date, default: Date.now }
});

NotificationSchema.index({ recipientId: 1, read: 1, createdAt: -1 });

export const Notification = mongoose.models.Notification
    || mongoose.model('Notification', NotificationSchema);

const ProjectReferenceSchema = new Schema(
    { name: String, members: [{ type: Schema.Types.ObjectId, ref: 'User' }] },
    { collection: 'projects', strict: false }
);
if (!mongoose.models.Project) mongoose.model('Project', ProjectReferenceSchema);

const UserReferenceSchema = new Schema(
    { name: String, email: String },
    { collection: 'users', strict: false }
);
if (!mongoose.models.User) mongoose.model('User', UserReferenceSchema);
