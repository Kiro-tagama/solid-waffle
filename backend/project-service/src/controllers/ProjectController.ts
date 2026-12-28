import { Response } from 'express';
import { Project, IProject } from '../models/Project';
import { AuthRequest } from '../middleware/auth';

async function notifyProjectMember(userId: string, projectId: string) {
    try {
        await fetch(`${process.env.NOTIFICATION_SERVICE_URL || 'http://127.0.0.1:5005'}/events/project-added`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'x-service-key': process.env.JWT_SECRET || 'your-secret-key'
            },
            body: JSON.stringify({ userId, projectId }),
            signal: AbortSignal.timeout(2500)
        });
    } catch (error) {
        console.warn('Could not deliver project membership notification', error);
    }
}

export class ProjectController {
    // Criar novo projeto
    async create(req: AuthRequest, res: Response) {
        try {
            const { name, description } = req.body;
            const owner = req.user.id; // Vem do middleware de autenticação

            const project = new Project({
                name,
                description,
                owner,
                members: [owner]
            });

            await project.save();
            await project.populate('owner', 'name email');
            res.status(201).json(project);
        } catch (error) {
            res.status(500).json({ message: 'Erro ao criar projeto', error });
        }
    }

    // Listar projetos do usuário
    async list(req: AuthRequest, res: Response) {
        try {
            const userId = req.user.id;
            const projects = await Project.find({
                $or: [
                    { owner: userId },
                    { members: userId }
                ]
            }).populate('owner', 'name email');

            res.json(projects);
        } catch (error) {
            res.status(500).json({ message: 'Erro ao listar projetos', error });
        }
    }

    // Obter projeto específico
    async get(req: AuthRequest, res: Response) {
        try {
            const project = await Project.findById(req.params.id)
                .populate('owner', 'name email')
                .populate('members', 'name email');

            if (!project) {
                return res.status(404).json({ message: 'Projeto não encontrado' });
            }

            res.json(project);
        } catch (error) {
            res.status(500).json({ message: 'Erro ao buscar projeto', error });
        }
    }

    // Atualizar projeto
    async update(req: AuthRequest, res: Response) {
        try {
            const { name, description } = req.body;
            const project = await Project.findById(req.params.id);

            if (!project) {
                return res.status(404).json({ message: 'Projeto não encontrado' });
            }

            // Verificar se o usuário é o dono do projeto
            if (project.owner.toString() !== req.user.id) {
                return res.status(403).json({ message: 'Sem permissão para atualizar este projeto' });
            }

            project.name = name || project.name;
            project.description = description || project.description;

            await project.save();
            await project.populate('owner', 'name email');
            res.json(project);
        } catch (error) {
            res.status(500).json({ message: 'Erro ao atualizar projeto', error });
        }
    }

    // Deletar projeto
    async delete(req: AuthRequest, res: Response) {
        try {
            const project = await Project.findById(req.params.id);

            if (!project) {
                return res.status(404).json({ message: 'Projeto não encontrado' });
            }

            // Verificar se o usuário é o dono do projeto
            if (project.owner.toString() !== req.user.id) {
                return res.status(403).json({ message: 'Sem permissão para deletar este projeto' });
            }

            await project.deleteOne();
            res.status(204).send();
        } catch (error) {
            res.status(500).json({ message: 'Erro ao deletar projeto', error });
        }
    }

    // Adicionar membro ao projeto
    async addMember(req: AuthRequest, res: Response) {
        try {
            const { userId } = req.body;
            const project = await Project.findById(req.params.id);

            if (!project) {
                return res.status(404).json({ message: 'Projeto não encontrado' });
            }

            // Verificar se o usuário é o dono do projeto
            if (project.owner.toString() !== req.user.id) {
                return res.status(403).json({ message: 'Sem permissão para adicionar membros' });
            }

            // Verificar se o usuário já é membro
            if (project.members.some(member => member.toString() === userId)) {
                return res.status(400).json({ message: 'Usuário já é membro do projeto' });
            }

            project.members.push(userId);
            await project.save();
            await notifyProjectMember(userId, project.id);

            res.json(project);
        } catch (error) {
            res.status(500).json({ message: 'Erro ao adicionar membro', error });
        }
    }

    // Remover membro do projeto
    async removeMember(req: AuthRequest, res: Response) {
        try {
            const { userId } = req.body;
            const project = await Project.findById(req.params.id);

            if (!project) {
                return res.status(404).json({ message: 'Projeto não encontrado' });
            }

            // Verificar se o usuário é o dono do projeto
            if (project.owner.toString() !== req.user.id) {
                return res.status(403).json({ message: 'Sem permissão para remover membros' });
            }

            // Não permitir remover o dono do projeto
            if (userId === project.owner.toString()) {
                return res.status(400).json({ message: 'Não é possível remover o dono do projeto' });
            }

            project.members = project.members.filter(
                member => member.toString() !== userId
            );

            await project.save();
            res.json(project);
        } catch (error) {
            res.status(500).json({ message: 'Erro ao remover membro', error });
        }
    }
}
