const express = require('express');
const router = express.Router();
const reviewController = require('../controllers/reviewController');
const auth = require('../middlewares/auth');

router.post('/', auth, reviewController.createReview);
router.get('/:hotelId', reviewController.getHotelReviews);

module.exports = router;
