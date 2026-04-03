// src/controllers/bookingController.js
const Booking = require('../Models/Booking');
const Room = require('../Models/Room');
const Hotel = require('../Models/Hotel');

// Fonction utilitaire : vérifie si deux plages de dates se chevauchent
function datesOverlap(start1, end1, start2, end2) {
  return start1 < end2 && start2 < end1;
}

// Créer une réservation
exports.createBooking = async (req, res) => {
  try {
    // 1. Vérifier que l'utilisateur est un client
    if (req.user.role !== 'client') {
      return res.status(403).json({ error: 'Seuls les clients peuvent réserver' });
    }

    const { roomId, hotelId, startDate, endDate, numberOfGuests } = req.body;

    // 2. Validation basique
    if (!roomId || !hotelId || !startDate || !endDate) {
      return res.status(400).json({ error: 'Champs requis manquants' });
    }

    const start = new Date(startDate);
    const end = new Date(endDate);

    if (start >= end) {
      return res.status(400).json({ error: 'La date de fin doit être après la date de début' });
    }

    if (start < new Date()) {
      return res.status(400).json({ error: 'Les réservations ne peuvent pas être dans le passé' });
    }

    // 3. Vérifier que la chambre existe et appartient à l'hôtel
    const room = await Room.findOne({ _id: roomId, hotelId });
    if (!room) {
      return res.status(404).json({ error: 'Chambre non trouvée ou ne correspond pas à cet hôtel' });
    }

    if (numberOfGuests > room.capacity) {
      return res.status(400).json({ error: `Le nombre de personnes dépasse la capacité (${room.capacity})` });
    }

    // 4. Vérifier les réservations existantes → chevauchement ?
    const existingBookings = await Booking.find({
      roomId,
      status: { $in: ['confirmed', 'pending'] }
    });

    const hasConflict = existingBookings.some(booking =>
      datesOverlap(
        new Date(booking.startDate),
        new Date(booking.endDate),
        start,
        end
      )
    );

    if (hasConflict) {
      return res.status(409).json({ error: 'Cette chambre n’est pas disponible pour les dates sélectionnées' });
    }

    // 5. Calculer le prix total
    const numberOfNights = Math.ceil((end - start) / (1000 * 60 * 60 * 24));
    const totalPrice = room.price * numberOfNights;

    // 6. Créer la réservation
    const booking = new Booking({
      clientId: req.user.id,
      roomId,
      hotelId,
      startDate: start,
      endDate: end,
      numberOfNights,
      numberOfGuests: numberOfGuests || 1,
      totalPrice,
      status: 'pending' // ou 'pending' si tu veux une validation hôtelier
    });

    await booking.save();

    res.status(201).json({
      message: 'Réservation créée avec succès',
      booking
    });

  } catch (err) {
    console.error('Erreur création réservation:', err);
    res.status(500).json({ error: 'Erreur serveur' });
  }
};

// Obtenir les réservations du client connecté
exports.getClientBookings = async (req, res) => {
  try {
    const bookings = await Booking.find({ clientId: req.user.id })
      .populate('roomId', 'number type price')
      .populate('hotelId', 'name city country')
      .sort({ createdAt: -1 });

    res.json(bookings);
  } catch (err) {
    console.error('Erreur récupération réservations:', err);
    res.status(500).json({ error: 'Erreur serveur' });
  }
};

// --- Espace Hôtelier ---

// Obtenir toutes les réservations des hôtels appartenant à l'hôtelier connecté
exports.getHotelierBookings = async (req, res) => {
  try {
    // 1. Trouver les hôtels de l'hôtelier
    const hotels = await Hotel.find({ ownerId: req.user.id });
    const hotelIds = hotels.map(h => h._id);

    // 2. Trouver les réservations pour ces hôtels
    const bookings = await Booking.find({ hotelId: { $in: hotelIds } })
      .populate('roomId', 'number type price')
      .populate('clientId', 'firstName lastName email phone') // Info du client
      .populate('hotelId', 'name')
      .sort({ createdAt: -1 });

    res.json(bookings);
  } catch (error) {
    console.error('Erreur getHotelierBookings:', error);
    res.status(500).json({ error: 'Erreur serveur' });
  }
};

// Mettre à jour le statut d'une réservation (confirmer/annuler)
exports.updateBookingStatus = async (req, res) => {
  const { id } = req.params;
  const { status } = req.body;

  const validStatuses = ['confirmed', 'cancelled', 'completed', 'pending'];
  if (!validStatuses.includes(status)) {
    return res.status(400).json({ error: 'Statut invalide' });
  }

  try {
    const booking = await Booking.findById(id).populate('hotelId');
    if (!booking) {
      return res.status(404).json({ error: 'Réservation non trouvée' });
    }

    // Vérifier que l'hôtel appartient bien à l'utilisateur connecté
    const hotel = await Hotel.findOne({ _id: booking.hotelId._id, ownerId: req.user.id });
    
    if (!hotel && req.user.role !== 'admin') {
      return res.status(403).json({ error: 'Non autorisé à modifier cette réservation' });
    }

    booking.status = status;
    await booking.save();

    res.json({ message: 'Statut mis à jour', booking });
  } catch (error) {
    console.error('Erreur updateBookingStatus:', error);
    res.status(500).json({ error: 'Erreur serveur' });
  }
};


// exports.getClientBookings = async (req, res) => {
//   try {
//     const bookings = await Booking.find({ clientId: req.user._id })
//       .populate('roomId')      // ✅ Popule les détails de la chambre
//       .populate('hotelId')     // ✅ Popule les détails de l'hôtel
//       .sort({ createdAt: -1 }); // Plus récent en premier

//     res.json(bookings);
//   } catch (error) {
//     console.error('Erreur getClientBookings:', error);
//     res.status(500).json({ error: error.message });
//   }
// };


