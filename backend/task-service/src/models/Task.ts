import mongoose, { Document, Schema } from 'mongoose';

export interface ITask {
    title: string;
    description?: string;
    assignedTo?: mongoose.Types.ObjectId;
    createdBy: mongoose.Types.ObjectId;
    status: 'TODO' | 'IN_PROGRESS' | 'DONE';
    priority: 'LOW' | 'MEDIUM' | 'HIGH';
    dueDate?: Date;
    createdAt: Date;
    updatedAt: Date;
}

export interface IProjectTasks extends Document {
    projectId: mongoose.Types.ObjectId;
    tasks: ITask[];
    createdAt: Date;
    updatedAt: Date;
}

const TaskSchema = new Schema({
    title: { type: String, required: true },
    description: { type: String },
    assignedTo: { type: Schema.Types.ObjectId, ref: 'User' },
    createdBy: { type: Schema.Types.ObjectId, ref: 'User', required: true },
    status: {
        type: String,
        enum: ['TODO', 'IN_PROGRESS', 'DONE'],
        default: 'TODO'
    },
    priority: {
        type: String,
        enum: ['LOW', 'MEDIUM', 'HIGH'],
        default: 'MEDIUM'
    },
    dueDate: { type: Date },
    createdAt: { type: Date, default: Date.now },
    updatedAt: { type: Date, default: Date.now }
});

const ProjectTasksSchema = new Schema({
    projectId: {
        type: Schema.Types.ObjectId,
        ref: 'Project',
        required: true,
        unique: true
    },
    tasks: [TaskSchema],
    createdAt: { type: Date, default: Date.now },
    updatedAt: { type: Date, default: Date.now }
});

// Middleware para atualizar o updatedAt antes de salvar
ProjectTasksSchema.pre('save', function (next) {
    this.updatedAt = new Date();
    next();
});

// Índices para melhorar performance
ProjectTasksSchema.index({ projectId: 1 });
ProjectTasksSchema.index({ 'tasks.assignedTo': 1 });
ProjectTasksSchema.index({ 'tasks.createdBy': 1 });
ProjectTasksSchema.index({ 'tasks.status': 1 });
ProjectTasksSchema.index({ 'tasks.priority': 1 });
ProjectTasksSchema.index({ 'tasks.dueDate': 1 });

export const ProjectTasks = mongoose.model<IProjectTasks>('ProjectTasks', ProjectTasksSchema); 