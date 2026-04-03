require('dotenv').config();

const express = require('express');
const mongoose = require('mongoose');
const cors = require('cors');

const app = express();
const PORT = process.env.PORT || 5000;

// Middlewares
app.use(cors());
app.use(express.json());

// Routes
const authRoutes = require('./src/routes/auth');
app.use('/api/auth', authRoutes);

const hotelRoutes = require('./src/routes/hotel');
app.use('/api/hotels', hotelRoutes);

const hoteliersRoutes = require('./src/routes/hoteliers');
app.use('/api/hoteliers', hoteliersRoutes);

// ✅ Booking routes (placées AVANT app.listen)
const bookingRoutes = require('./src/routes/booking');
app.use('/api/bookings', bookingRoutes);

const reviewRoutes = require('./src/routes/review');
app.use('/api/reviews', reviewRoutes);

// Connexion MongoDB
mongoose.connect(process.env.MONGODB_URI)
  .then(() => console.log('✅ MongoDB connecté'))
  .catch(err => console.error('❌ Erreur MongoDB:', err));

// Route de test
app.get('/', (req, res) => {
  res.json({ message: 'Backend prêt ✅' });
});

// Démarrage du serveur (toujours à la toute fin)
app.listen(PORT, '0.0.0.0', () => {
  console.log(`🟢 Serveur en écoute sur http://0.0.0.0:${PORT}`);
});