const express = require('express');
const { verifyToken } = require('../middleware/authMiddleware');
const transactionController = require('../controllers/transactionController');

const router = express.Router();

router.use(verifyToken);

router.get('/', transactionController.getTransactions);
router.get('/:id', transactionController.getTransactionById);
router.post('/', transactionController.createTransaction);
router.put('/:id', transactionController.updateTransaction);
router.delete('/:id', transactionController.deleteTransaction);

module.exports = router;
