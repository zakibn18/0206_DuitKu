const express = require('express');
const { verifyToken, isAdmin } = require('../middleware/authMiddleware');
const adminController = require('../controllers/adminController');

const router = express.Router();

router.use(verifyToken, isAdmin);

router.get('/stats', adminController.getStats);

router.get('/categories', adminController.getDefaultCategories);
router.post('/categories', adminController.createDefaultCategory);
router.put('/categories/:id', adminController.updateDefaultCategory);
router.delete('/categories/:id', adminController.deleteDefaultCategory);

router.get('/users', adminController.getUsers);
router.put('/users/:id/status', adminController.updateUserStatus);

module.exports = router;
