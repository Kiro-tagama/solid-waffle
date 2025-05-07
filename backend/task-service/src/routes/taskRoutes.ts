import { Router } from 'express';
import { TaskController } from '../controllers/TaskController';
import { authMiddleware } from '../middleware/auth';

const router = Router();
const taskController = new TaskController();

// Todas as rotas requerem autenticação
router.use(authMiddleware);

// Rotas básicas CRUD
router.post('/', taskController.create);
router.get('/', taskController.list);
router.get('/:id', taskController.get);
router.put('/:id', taskController.update);
router.delete('/:id', taskController.delete);

// Rotas específicas para tarefas
router.patch('/:id/status', taskController.updateStatus);
router.patch('/:id/assign', taskController.assignTask);

export default router; 