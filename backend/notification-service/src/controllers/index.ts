import { Request, Response } from 'express';
import jwt from 'jsonwebtoken';
import mongoose from 'mongoose';
import { Notification } from '../models';

type AuthenticatedRequest = Request & { userId?: string };

export function authenticate(req: AuthenticatedRequest, res: Response, next: () => void) {
    const [scheme, token] = (req.headers.authorization || '').split(' ');
    if (scheme?.toLowerCase() !== 'bearer' || !token) {
        return res.status(401).json({ message: 'Token não fornecido' });
    }
    try {
        const decoded = jwt.verify(token, process.env.JWT_SECRET || 'your-secret-key') as { userId?: string; id?: string };
        req.userId = decoded.userId || decoded.id;
        if (!req.userId) return res.status(401).json({ message: 'Token inválido' });
        return next();
    } catch {
        return res.status(401).json({ message: 'Token inválido' });
    }
}

export async function listNotifications(req: AuthenticatedRequest, res: Response) {
    const notifications = await Notification.find({ recipientId: req.userId })
        .sort({ createdAt: -1 })
        .limit(100)
        .lean();
    return res.json(notifications);
}

export async function markNotificationsRead(req: AuthenticatedRequest, res: Response) {
    const result = await Notification.updateMany({ recipientId: req.userId, read: false }, { $set: { read: true } });
    return res.json({ updated: result.modifiedCount });
}

export function authenticateService(req: Request, res: Response, next: () => void) {
    const supplied = req.header('x-service-key');
    const expected = process.env.JWT_SECRET || 'your-secret-key';
    if (!supplied || supplied !== expected) return res.status(401).json({ message: 'Serviço não autorizado' });
    return next();
}

export async function createProjectAddedEvent(req: Request, res: Response) {
    const { userId, projectId } = req.body;
    if (!mongoose.isValidObjectId(userId) || !mongoose.isValidObjectId(projectId)) {
        return res.status(400).json({ message: 'userId e projectId são obrigatórios' });
    }
    const Project = mongoose.model('Project');
    const project = await Project.findById(projectId).select('name members').lean();
    if (!project || !project.members.some((member: { toString(): string }) => member.toString() === userId)) {
        return res.status(404).json({ message: 'Projeto ou membro não encontrado' });
    }
    await Notification.create({
        recipientId: userId,
        projectId,
        projectName: project.name || 'Projeto',
        type: 'project_added',
        message: `Você foi incluído no projeto ${project.name || 'Projeto'}`
    });
    return res.status(201).json({ created: true });
}

export async function createChatMessageEvent(req: Request, res: Response) {
    const { projectId, senderId, activeUserIds = [] } = req.body;
    if (!mongoose.isValidObjectId(projectId) || !mongoose.isValidObjectId(senderId) || !Array.isArray(activeUserIds)) {
        return res.status(400).json({ message: 'Dados da mensagem inválidos' });
    }
    const Project = mongoose.model('Project');
    const User = mongoose.model('User');
    const project = await Project.findById(projectId).select('name members').lean();
    if (!project) return res.status(404).json({ message: 'Projeto não encontrado' });

    const activeIds = new Set<string>([senderId, ...activeUserIds.map(String)]);
    const recipients = project.members
        .map((member: { toString(): string }) => member.toString())
        .filter((memberId: string) => !activeIds.has(memberId));
    if (recipients.length === 0) return res.status(202).json({ created: 0 });

    const sender = await User.findById(senderId).select('name').lean();
    const senderName = sender?.name || 'Alguém';
    const projectName = project.name || 'Projeto';
    await Notification.insertMany(recipients.map((recipientId: string) => ({
        recipientId,
        projectId,
        projectName,
        type: 'chat_message',
        message: `Nova mensagem de ${senderName} em ${projectName}`
    })));
    return res.status(201).json({ created: recipients.length });
}
