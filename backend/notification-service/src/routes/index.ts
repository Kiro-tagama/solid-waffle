import { Router } from 'express';
import {
    authenticate,
    authenticateService,
    createChatMessageEvent,
    createProjectAddedEvent,
    listNotifications,
    markNotificationsRead
} from '../controllers';

const router = Router();

router.get('/notifications', authenticate, listNotifications);
router.patch('/notifications/read', authenticate, markNotificationsRead);
router.post('/events/project-added', authenticateService, createProjectAddedEvent);
router.post('/events/chat-message', authenticateService, createChatMessageEvent);

export default router;
