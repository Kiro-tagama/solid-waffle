import mongoose, { Document, Schema } from 'mongoose';

export interface ITask extends Document {
    title: string;
    description?: string;
    projectId: mongoose.Types.ObjectId;
    createdBy: mongoose.Types.ObjectId;
    assignedTo?: mongoose.Types.ObjectId;
    priority?: string;
    status: 'todo' | 'in-progress' | 'done';
    dueDate?: Date;
    createdAt: Date;
}

const TaskSchema = new Schema({
    title: { type: String, required: true },
    description: { type: String },
    projectId: { type: Schema.Types.ObjectId, ref: 'Project', required: true },
    createdBy: { type: Schema.Types.ObjectId, required: true },
    assignedTo: { type: Schema.Types.ObjectId, ref: 'User' },
    priority: { type: String },
    status: {
        type: String,
        enum: ['todo', 'in-progress', 'done'],
        default: 'todo'
    },
    dueDate: { type: Date },
    createdAt: { type: Date, default: Date.now }
});

export const Task = mongoose.model<ITask>('Task', TaskSchema);
