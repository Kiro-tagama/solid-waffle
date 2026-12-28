import { Request, Response } from 'express';
import mongoose from 'mongoose';
import { AuthenticatedRequest } from '../middleware/auth';
import { Project } from '../models/Project';

const idOf = (value: unknown): string => String(value);
const serialize = (project: { _id: unknown; name: string; description?: string; owner: unknown; members: unknown[]; createdAt?: Date }) => {
    const ownerId = idOf(project.owner);
    const members = project.members.map(idOf);
    return {
        _id: idOf(project._id), id: idOf(project._id), name: project.name,
        ...(project.description !== undefined ? { description: project.description } : {}),
        ownerId, owner: ownerId, members, createdAt: project.createdAt
    };
};
const validId = (id: string): boolean => mongoose.isValidObjectId(id);

export class ProjectController {
    async create(req: AuthenticatedRequest, res: Response) {
        try {
            const { name, description } = req.body;
            if (typeof name !== 'string' || !name.trim()) return res.status(400).json({ message: 'Project name is required' });
            const owner = req.user!.id;
            const project = await Project.create({ name: name.trim(), description, owner, members: [owner] });
            return res.status(201).json(serialize(project));
        } catch {
            return res.status(500).json({ message: 'Erro ao criar projeto' });
        }
    }

    async list(req: AuthenticatedRequest, res: Response) {
        try {
            const projects = await Project.find({ $or: [{ owner: req.user!.id }, { members: req.user!.id }] }).sort({ createdAt: -1 });
            return res.json(projects.map(serialize));
        } catch {
            return res.status(500).json({ message: 'Erro ao listar projetos' });
        }
    }

    async get(req: AuthenticatedRequest, res: Response) {
        try {
            if (!validId(req.params.id)) return res.status(400).json({ message: 'Invalid project id' });
            const project = await Project.findById(req.params.id);
            if (!project) return res.status(404).json({ message: 'Projeto não encontrado' });
            if (!project.members.some(member => idOf(member) === req.user!.id) && idOf(project.owner) !== req.user!.id) return res.status(403).json({ message: 'Sem permissão para acessar este projeto' });
            return res.json(serialize(project));
        } catch {
            return res.status(500).json({ message: 'Erro ao buscar projeto' });
        }
    }

    async update(req: AuthenticatedRequest, res: Response) {
        try {
            if (!validId(req.params.id)) return res.status(400).json({ message: 'Invalid project id' });
            const project = await Project.findById(req.params.id);
            if (!project) return res.status(404).json({ message: 'Projeto não encontrado' });
            if (idOf(project.owner) !== req.user!.id) return res.status(403).json({ message: 'Sem permissão para atualizar este projeto' });
            const { name, description } = req.body;
            if (name !== undefined && (typeof name !== 'string' || !name.trim())) return res.status(400).json({ message: 'Project name is required' });
            if (name !== undefined) project.name = name.trim();
            if (description !== undefined) project.description = description;
            await project.save();
            return res.json(serialize(project));
        } catch {
            return res.status(500).json({ message: 'Erro ao atualizar projeto' });
        }
    }

    async delete(req: AuthenticatedRequest, res: Response) {
        try {
            if (!validId(req.params.id)) return res.status(400).json({ message: 'Invalid project id' });
            const project = await Project.findById(req.params.id);
            if (!project) return res.status(404).json({ message: 'Projeto não encontrado' });
            if (idOf(project.owner) !== req.user!.id) return res.status(403).json({ message: 'Sem permissão para deletar este projeto' });
            await project.deleteOne();
            return res.status(204).send();
        } catch {
            return res.status(500).json({ message: 'Erro ao deletar projeto' });
        }
    }

    async addMember(req: AuthenticatedRequest, res: Response) {
        try {
            if (!validId(req.params.id)) return res.status(400).json({ message: 'Invalid project id' });
            const { userId } = req.body;
            if (typeof userId !== 'string' || !validId(userId)) return res.status(400).json({ message: 'Valid userId is required' });
            const project = await Project.findById(req.params.id);
            if (!project) return res.status(404).json({ message: 'Projeto não encontrado' });
            if (idOf(project.owner) !== req.user!.id) return res.status(403).json({ message: 'Sem permissão para adicionar membros' });
            if (project.members.some(member => idOf(member) === userId)) return res.status(400).json({ message: 'Usuário já é membro do projeto' });
            project.members.push(new mongoose.Types.ObjectId(userId));
            await project.save();
            return res.json(serialize(project));
        } catch {
            return res.status(500).json({ message: 'Erro ao adicionar membro' });
        }
    }

    async removeMember(req: AuthenticatedRequest, res: Response) {
        try {
            if (!validId(req.params.id)) return res.status(400).json({ message: 'Invalid project id' });
            const { userId } = req.body;
            if (typeof userId !== 'string' || !validId(userId)) return res.status(400).json({ message: 'Valid userId is required' });
            const project = await Project.findById(req.params.id);
            if (!project) return res.status(404).json({ message: 'Projeto não encontrado' });
            if (idOf(project.owner) !== req.user!.id) return res.status(403).json({ message: 'Sem permissão para remover membros' });
            if (userId === idOf(project.owner)) return res.status(400).json({ message: 'Não é possível remover o dono do projeto' });
            project.members = project.members.filter(member => idOf(member) !== userId) as typeof project.members;
            await project.save();
            return res.json(serialize(project));
        } catch {
            return res.status(500).json({ message: 'Erro ao remover membro' });
        }
    }
}
