const express = require('express');
const { verifyToken } = require('../middleware/authMiddleware');
const budgetController = require('../controllers/budgetController');

const router = express.Router();

router.use(verifyToken);

router.get('/', budgetController.getBudgets);
router.post('/', budgetController.createBudget);
router.put('/:id', budgetController.updateBudget);
router.delete('/:id', budgetController.deleteBudget);

module.exports = router;
