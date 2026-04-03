// src/routes/booking.js
const express = require('express');
const router = express.Router();
const auth = require('../middlewares/auth');
const { createBooking, getClientBookings } = require('../controllers/bookingController');

// Toute route nécessite l'authentification
router.use(auth);

// Créer une réservation
router.post('/', createBooking);

// Voir mes réservations (Client)
router.get('/me', getClientBookings);

// --- Routes Hôtelier ---
const { getHotelierBookings, updateBookingStatus } = require('../controllers/bookingController');

// Voir les réservations de ses hôtels
router.get('/hotelier', getHotelierBookings);

// Changer le statut d'une réservation
router.patch('/:id/status', updateBookingStatus);

module.exports = router;