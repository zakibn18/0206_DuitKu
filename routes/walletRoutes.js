const express = require('express');
const { verifyToken } = require('../middleware/authMiddleware');
const walletController = require('../controllers/walletController');

const router = express.Router();

router.use(verifyToken);

router.get('/', walletController.getWallets);
router.get('/:id', walletController.getWalletById);
router.post('/', walletController.createWallet);
router.put('/:id', walletController.updateWallet);
router.delete('/:id', walletController.deleteWallet);

module.exports = router;
