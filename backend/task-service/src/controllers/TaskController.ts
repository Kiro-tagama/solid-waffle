import { Request, Response } from 'express';
import { Task, ITask } from '../models/Task';
import { Project } from '../models/Project';

export class TaskController {
    // Criar nova tarefa
    async create(req: Request, res: Response) {
        try {
            const { title, description, projectId, assignedTo, priority, dueDate } = req.body;
            const createdBy = req.user.id;

            // Verificar se o projeto existe e se o usuário tem acesso
            const project = await Project.findById(projectId);
            if (!project) {
                return res.status(404).json({ message: 'Projeto não encontrado' });
            }

            // Verificar se o usuário é membro do projeto
            if (!project.members.includes(createdBy)) {
                return res.status(403).json({ message: 'Sem permissão para criar tarefas neste projeto' });
            }

            const task = new Task({
                title,
                description,
                project: projectId,
                assignedTo,
                createdBy,
                priority,
                dueDate
            });

            await task.save();
            res.status(201).json(task);
        } catch (error) {
            res.status(500).json({ message: 'Erro ao criar tarefa', error });
        }
    }

    // Listar tarefas de um projeto
    async list(req: Request, res: Response) {
        try {
            const { projectId, status, assignedTo, priority } = req.query;
            const userId = req.user.id;

            // Construir query
            const query: any = { project: projectId };

            // Adicionar filtros se fornecidos
            if (status) query.status = status;
            if (assignedTo) query.assignedTo = assignedTo;
            if (priority) query.priority = priority;

            // Verificar se o usuário tem acesso ao projeto
            const project = await Project.findById(projectId);
            if (!project) {
                return res.status(404).json({ message: 'Projeto não encontrado' });
            }

            if (!project.members.includes(userId)) {
                return res.status(403).json({ message: 'Sem permissão para ver tarefas deste projeto' });
            }

            const tasks = await Task.find(query)
                .populate('assignedTo', 'name email')
                .populate('createdBy', 'name email')
                .sort({ createdAt: -1 });

            res.json(tasks);
        } catch (error) {
            res.status(500).json({ message: 'Erro ao listar tarefas', error });
        }
    }

    // Obter tarefa específica
    async get(req: Request, res: Response) {
        try {
            const task = await Task.findById(req.params.id)
                .populate('assignedTo', 'name email')
                .populate('createdBy', 'name email');

            if (!task) {
                return res.status(404).json({ message: 'Tarefa não encontrada' });
            }

            // Verificar se o usuário tem acesso ao projeto
            const project = await Project.findById(task.project);
            if (!project.members.includes(req.user.id)) {
                return res.status(403).json({ message: 'Sem permissão para ver esta tarefa' });
            }

            res.json(task);
        } catch (error) {
            res.status(500).json({ message: 'Erro ao buscar tarefa', error });
        }
    }

    // Atualizar tarefa
    async update(req: Request, res: Response) {
        try {
            const { title, description, status, assignedTo, priority, dueDate } = req.body;
            const task = await Task.findById(req.params.id);

            if (!task) {
                return res.status(404).json({ message: 'Tarefa não encontrada' });
            }

            // Verificar se o usuário tem acesso ao projeto
            const project = await Project.findById(task.project);
            if (!project.members.includes(req.user.id)) {
                return res.status(403).json({ message: 'Sem permissão para atualizar esta tarefa' });
            }

            // Atualizar campos
            if (title) task.title = title;
            if (description !== undefined) task.description = description;
            if (status) task.status = status;
            if (assignedTo) task.assignedTo = assignedTo;
            if (priority) task.priority = priority;
            if (dueDate) task.dueDate = dueDate;

            await task.save();
            res.json(task);
        } catch (error) {
            res.status(500).json({ message: 'Erro ao atualizar tarefa', error });
        }
    }

    // Deletar tarefa
    async delete(req: Request, res: Response) {
        try {
            const task = await Task.findById(req.params.id);

            if (!task) {
                return res.status(404).json({ message: 'Tarefa não encontrada' });
            }

            // Verificar se o usuário é o criador da tarefa ou dono do projeto
            const project = await Project.findById(task.project);
            if (task.createdBy.toString() !== req.user.id &&
                project.owner.toString() !== req.user.id) {
                return res.status(403).json({ message: 'Sem permissão para deletar esta tarefa' });
            }

            await task.deleteOne();
            res.status(204).send();
        } catch (error) {
            res.status(500).json({ message: 'Erro ao deletar tarefa', error });
        }
    }

    // Atualizar status da tarefa
    async updateStatus(req: Request, res: Response) {
        try {
            const { status } = req.body;
            const task = await Task.findById(req.params.id);

            if (!task) {
                return res.status(404).json({ message: 'Tarefa não encontrada' });
            }

            // Verificar se o usuário tem acesso ao projeto
            const project = await Project.findById(task.project);
            if (!project.members.includes(req.user.id)) {
                return res.status(403).json({ message: 'Sem permissão para atualizar esta tarefa' });
            }

            task.status = status;
            await task.save();
            res.json(task);
        } catch (error) {
            res.status(500).json({ message: 'Erro ao atualizar status da tarefa', error });
        }
    }

    // Atribuir tarefa a um usuário
    async assignTask(req: Request, res: Response) {
        try {
            const { assignedTo } = req.body;
            const task = await Task.findById(req.params.id);

            if (!task) {
                return res.status(404).json({ message: 'Tarefa não encontrada' });
            }

            // Verificar se o usuário tem acesso ao projeto
            const project = await Project.findById(task.project);
            if (!project.members.includes(req.user.id)) {
                return res.status(403).json({ message: 'Sem permissão para atribuir esta tarefa' });
            }

            // Verificar se o usuário atribuído é membro do projeto
            if (!project.members.includes(assignedTo)) {
                return res.status(400).json({ message: 'Usuário não é membro do projeto' });
            }

            task.assignedTo = assignedTo;
            await task.save();
            res.json(task);
        } catch (error) {
            res.status(500).json({ message: 'Erro ao atribuir tarefa', error });
        }
    }
} 