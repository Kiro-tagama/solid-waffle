import { Response } from 'express';
import { Task } from '../models/Task';
import { Project } from '../models/Project';
import { AuthRequest } from '../middleware/auth';

const isMember = (project: { members: { toString(): string }[] }, userId: string) =>
    project.members.some((member) => member.toString() === userId);

export class TaskController {
    async create(req: AuthRequest, res: Response) {
        try {
            const { title, description, projectId, assignedTo, dueDate } = req.body;
            if (!title || !projectId) {
                return res.status(400).json({ message: 'Título e projeto são obrigatórios' });
            }

            const project = await Project.findById(projectId);
            if (!project) return res.status(404).json({ message: 'Projeto não encontrado' });
            if (!isMember(project, req.user.id)) {
                return res.status(403).json({ message: 'Sem permissão para criar tarefas neste projeto' });
            }

            const task = new Task({
                title,
                description,
                projectId,
                assignedTo,
                createdBy: req.user.id,
                dueDate
            });
            await task.save();
            res.status(201).json(task);
        } catch (error) {
            res.status(500).json({ message: 'Erro ao criar tarefa', error });
        }
    }

    async list(req: AuthRequest, res: Response) {
        try {
            const { projectId, status, assignedTo, priority } = req.query;
            if (typeof projectId !== 'string' || !projectId) {
                return res.status(400).json({ message: 'projectId é obrigatório' });
            }

            const project = await Project.findById(projectId);
            if (!project) return res.status(404).json({ message: 'Projeto não encontrado' });
            if (!isMember(project, req.user.id)) {
                return res.status(403).json({ message: 'Sem permissão para ver tarefas deste projeto' });
            }

            const query: Record<string, unknown> = { projectId };
            if (status) query.status = status;
            if (assignedTo) query.assignedTo = assignedTo;
            if (priority) query.priority = priority;

            const tasks = await Task.find(query)
                .populate('assignedTo', 'name email')
                .populate('createdBy', 'name email')
                .sort({ createdAt: -1 });
            res.json(tasks);
        } catch (error) {
            res.status(500).json({ message: 'Erro ao listar tarefas', error });
        }
    }

    async get(req: AuthRequest, res: Response) {
        try {
            const task = await Task.findById(req.params.id)
                .populate('assignedTo', 'name email')
                .populate('createdBy', 'name email');
            if (!task) return res.status(404).json({ message: 'Tarefa não encontrada' });

            const project = await Project.findById(task.projectId);
            if (!project) return res.status(404).json({ message: 'Projeto não encontrado' });
            if (!isMember(project, req.user.id)) {
                return res.status(403).json({ message: 'Sem permissão para ver esta tarefa' });
            }
            res.json(task);
        } catch (error) {
            res.status(500).json({ message: 'Erro ao buscar tarefa', error });
        }
    }

    async update(req: AuthRequest, res: Response) {
        try {
            const { title, description, status, assignedTo, dueDate } = req.body;
            const task = await Task.findById(req.params.id);
            if (!task) return res.status(404).json({ message: 'Tarefa não encontrada' });

            const project = await Project.findById(task.projectId);
            if (!project) return res.status(404).json({ message: 'Projeto não encontrado' });
            if (!isMember(project, req.user.id)) {
                return res.status(403).json({ message: 'Sem permissão para atualizar esta tarefa' });
            }

            if (title !== undefined) task.title = title;
            if (description !== undefined) task.description = description;
            if (status !== undefined) task.status = status;
            if (assignedTo !== undefined) task.assignedTo = assignedTo;
            if (dueDate !== undefined) task.dueDate = dueDate;
            await task.save();
            res.json(task);
        } catch (error) {
            res.status(500).json({ message: 'Erro ao atualizar tarefa', error });
        }
    }

    async delete(req: AuthRequest, res: Response) {
        try {
            const task = await Task.findById(req.params.id);
            if (!task) return res.status(404).json({ message: 'Tarefa não encontrada' });

            const project = await Project.findById(task.projectId);
            if (!project) return res.status(404).json({ message: 'Projeto não encontrado' });
            if (task.createdBy.toString() !== req.user.id && project.owner.toString() !== req.user.id) {
                return res.status(403).json({ message: 'Sem permissão para deletar esta tarefa' });
            }

            await task.deleteOne();
            res.status(204).send();
        } catch (error) {
            res.status(500).json({ message: 'Erro ao deletar tarefa', error });
        }
    }

    async updateStatus(req: AuthRequest, res: Response) {
        try {
            const task = await Task.findById(req.params.id);
            if (!task) return res.status(404).json({ message: 'Tarefa não encontrada' });

            const project = await Project.findById(task.projectId);
            if (!project) return res.status(404).json({ message: 'Projeto não encontrado' });
            if (!isMember(project, req.user.id)) {
                return res.status(403).json({ message: 'Sem permissão para atualizar esta tarefa' });
            }

            task.status = req.body.status;
            await task.save();
            res.json(task);
        } catch (error) {
            res.status(500).json({ message: 'Erro ao atualizar status da tarefa', error });
        }
    }

    async assignTask(req: AuthRequest, res: Response) {
        try {
            const task = await Task.findById(req.params.id);
            if (!task) return res.status(404).json({ message: 'Tarefa não encontrada' });

            const project = await Project.findById(task.projectId);
            if (!project) return res.status(404).json({ message: 'Projeto não encontrado' });
            if (!isMember(project, req.user.id)) {
                return res.status(403).json({ message: 'Sem permissão para atribuir esta tarefa' });
            }
            if (!isMember(project, req.body.assignedTo)) {
                return res.status(400).json({ message: 'Usuário não é membro do projeto' });
            }

            task.assignedTo = req.body.assignedTo;
            await task.save();
            res.json(task);
        } catch (error) {
            res.status(500).json({ message: 'Erro ao atribuir tarefa', error });
        }
    }
}
