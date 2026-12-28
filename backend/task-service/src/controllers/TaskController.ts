import { Request, Response } from 'express';
import mongoose from 'mongoose';
import { Task } from '../models/Task';

type ProjectSummary = {
    id: string;
    ownerId: string;
    members: string[];
};

const TASK_STATUSES = ['todo', 'in-progress', 'done'] as const;

export class TaskController {
    constructor() {
        this.create = this.create.bind(this);
        this.list = this.list.bind(this);
        this.get = this.get.bind(this);
        this.update = this.update.bind(this);
        this.delete = this.delete.bind(this);
        this.updateStatus = this.updateStatus.bind(this);
        this.assignTask = this.assignTask.bind(this);
    }

    private async getAccessibleProject(req: Request, res: Response, projectId: string): Promise<ProjectSummary | null> {
        if (!mongoose.Types.ObjectId.isValid(projectId)) {
            res.status(400).json({ message: 'ID de projeto inválido' });
            return null;
        }

        const authorization = req.headers.authorization;
        if (!authorization) {
            res.status(401).json({ message: 'Token não fornecido' });
            return null;
        }

        const projectServiceUrl = (process.env.PROJECT_SERVICE_URL || 'http://localhost:5002').replace(/\/+$/, '');

        try {
            const response = await fetch(`${projectServiceUrl}/${encodeURIComponent(projectId)}`, {
                headers: {
                    Authorization: authorization,
                    ...(typeof res.locals.requestId === 'string' ? { 'x-request-id': res.locals.requestId } : {})
                },
                signal: AbortSignal.timeout(3000)
            });

            if (response.status === 403) {
                res.status(403).json({ message: 'Sem permissão para acessar este projeto' });
                return null;
            }
            if (response.status === 404) {
                res.status(404).json({ message: 'Projeto não encontrado' });
                return null;
            }
            if (!response.ok) {
                res.status(503).json({ message: 'Serviço de projetos indisponível' });
                return null;
            }

            return await response.json() as ProjectSummary;
        } catch {
            res.status(503).json({ message: 'Serviço de projetos indisponível' });
            return null;
        }
    }

    async create(req: Request, res: Response): Promise<void> {
        const userId = req.user?.id;
        if (!userId) {
            res.status(401).json({ message: 'Não autenticado' });
            return;
        }

        const { title, description, projectId, assignedTo, priority, dueDate } = req.body;
        if (typeof title !== 'string' || title.trim().length === 0 || typeof projectId !== 'string') {
            res.status(400).json({ message: 'Título e projectId são obrigatórios' });
            return;
        }

        const project = await this.getAccessibleProject(req, res, projectId);
        if (!project) return;
        if (assignedTo && !project.members.includes(String(assignedTo))) {
            res.status(400).json({ message: 'Usuário atribuído não é membro do projeto' });
            return;
        }

        try {
            const task = await Task.create({
                title: title.trim(),
                description,
                projectId,
                assignedTo: assignedTo || undefined,
                createdBy: userId,
                priority,
                dueDate
            });
            res.status(201).json(task);
        } catch {
            res.status(400).json({ message: 'Dados da tarefa inválidos' });
        }
    }

    async list(req: Request, res: Response): Promise<void> {
        const projectId = typeof req.query.projectId === 'string' ? req.query.projectId : '';
        if (!projectId) {
            res.status(400).json({ message: 'projectId é obrigatório' });
            return;
        }

        const project = await this.getAccessibleProject(req, res, projectId);
        if (!project) return;

        const query: Record<string, unknown> = { projectId };
        for (const key of ['status', 'assignedTo', 'priority'] as const) {
            const value = req.query[key];
            if (typeof value === 'string' && value.length > 0) query[key] = value;
        }

        try {
            const tasks = await Task.find(query).sort({ createdAt: -1 });
            res.json(tasks);
        } catch {
            res.status(500).json({ message: 'Erro ao listar tarefas' });
        }
    }

    async get(req: Request, res: Response): Promise<void> {
        if (!mongoose.Types.ObjectId.isValid(req.params.id)) {
            res.status(400).json({ message: 'ID de tarefa inválido' });
            return;
        }

        try {
            const task = await Task.findById(req.params.id);
            if (!task) {
                res.status(404).json({ message: 'Tarefa não encontrada' });
                return;
            }

            const project = await this.getAccessibleProject(req, res, task.projectId.toString());
            if (!project) return;
            res.json(task);
        } catch {
            res.status(500).json({ message: 'Erro ao buscar tarefa' });
        }
    }

    async update(req: Request, res: Response): Promise<void> {
        if (!mongoose.Types.ObjectId.isValid(req.params.id)) {
            res.status(400).json({ message: 'ID de tarefa inválido' });
            return;
        }

        try {
            const task = await Task.findById(req.params.id);
            if (!task) {
                res.status(404).json({ message: 'Tarefa não encontrada' });
                return;
            }

            const project = await this.getAccessibleProject(req, res, task.projectId.toString());
            if (!project) return;

            const { title, description, status, assignedTo, priority, dueDate } = req.body;
            if (title !== undefined && (typeof title !== 'string' || title.trim().length === 0)) {
                res.status(400).json({ message: 'Título inválido' });
                return;
            }
            if (status !== undefined && !TASK_STATUSES.includes(status)) {
                res.status(400).json({ message: 'Status inválido' });
                return;
            }
            if (assignedTo && !project.members.includes(String(assignedTo))) {
                res.status(400).json({ message: 'Usuário atribuído não é membro do projeto' });
                return;
            }

            if (title !== undefined) task.title = title.trim();
            if (description !== undefined) task.description = description;
            if (status !== undefined) task.status = status;
            if (assignedTo !== undefined) task.assignedTo = assignedTo || undefined;
            if (priority !== undefined) task.priority = priority;
            if (dueDate !== undefined) task.dueDate = dueDate || undefined;

            await task.save();
            res.json(task);
        } catch {
            res.status(400).json({ message: 'Dados da tarefa inválidos' });
        }
    }

    async delete(req: Request, res: Response): Promise<void> {
        if (!mongoose.Types.ObjectId.isValid(req.params.id)) {
            res.status(400).json({ message: 'ID de tarefa inválido' });
            return;
        }

        try {
            const task = await Task.findById(req.params.id);
            if (!task) {
                res.status(404).json({ message: 'Tarefa não encontrada' });
                return;
            }

            const project = await this.getAccessibleProject(req, res, task.projectId.toString());
            if (!project) return;
            if (task.createdBy.toString() !== req.user?.id && project.ownerId !== req.user?.id) {
                res.status(403).json({ message: 'Sem permissão para deletar esta tarefa' });
                return;
            }

            await task.deleteOne();
            res.status(204).send();
        } catch {
            res.status(500).json({ message: 'Erro ao deletar tarefa' });
        }
    }

    async updateStatus(req: Request, res: Response): Promise<void> {
        const { status } = req.body;
        if (!TASK_STATUSES.includes(status)) {
            res.status(400).json({ message: 'Status inválido' });
            return;
        }
        await this.update(req, res);
    }

    async assignTask(req: Request, res: Response): Promise<void> {
        const { assignedTo } = req.body;
        if (typeof assignedTo !== 'string' || !mongoose.Types.ObjectId.isValid(assignedTo)) {
            res.status(400).json({ message: 'assignedTo inválido' });
            return;
        }
        await this.update(req, res);
    }
}
