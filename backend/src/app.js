const express = require('express');
const mongoose = require('mongoose');
const cors = require('cors');
require('dotenv').config();

const app = express();



// Middlewares
app.use(cors());
app.use(express.json());

// Routes
const hotelRoutes = require('./routes/hotel');
app.use('/hotels', hotelRoutes);


// Connexion à MongoDB
mongoose.connect(process.env.MONGODB_URI)
  .then(() => console.log('✅ MongoDB connecté'))
  .catch(err => console.error('❌ Erreur MongoDB:', err));

// Route de test
app.get('/', (req, res) => {
  res.json({ message: 'Backend prêt ✅' });
});

module.exports = app;