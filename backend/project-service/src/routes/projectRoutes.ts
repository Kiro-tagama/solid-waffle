import { Router } from 'express';
import { ProjectController } from '../controllers/ProjectController';
import { authMiddleware } from '../middleware/auth';

const router = Router();
const projectController = new ProjectController();

// Todas as rotas requerem autenticação
router.use(authMiddleware);

// Rotas básicas CRUD
router.post('/', projectController.create);
router.get('/', projectController.list);
router.get('/:id', projectController.get);
router.put('/:id', projectController.update);
router.delete('/:id', projectController.delete);

// Rotas de gerenciamento de membros
router.post('/:id/members', projectController.addMember);
router.delete('/:id/members', projectController.removeMember);

export default router; 