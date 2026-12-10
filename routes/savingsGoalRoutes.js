const express = require('express');
const { verifyToken } = require('../middleware/authMiddleware');
const savingsGoalController = require('../controllers/savingsGoalController');

const router = express.Router();

router.use(verifyToken);

router.get('/', savingsGoalController.getSavingsGoals);
router.post('/', savingsGoalController.createSavingsGoal);
router.put('/:id', savingsGoalController.updateSavingsGoal);
router.patch('/:id/deposit', savingsGoalController.depositSavingsGoal);
router.delete('/:id', savingsGoalController.deleteSavingsGoal);

module.exports = router;
