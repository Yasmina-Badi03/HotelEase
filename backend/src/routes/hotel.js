const express = require('express');
const router = express.Router();
const Hotel = require('../Models/Hotel');
const Room = require('../Models/Room');
const upload = require('../middlewares/upload');
const auth = require('../middlewares/auth');
const { updateHotel } = require('../controllers/hotelController');

// ========== ROUTES PUBLIQUES (SANS AUTH) ==========

// GET /hotels (liste tous les hôtels)
router.get('/', async (req, res) => {
  console.log('Requête reçue pour lister les hôtels');
  try {
    const hotels = await Hotel.find();
    if (hotels.length === 0) {
      console.log('Aucun hôtel trouvé dans la DB');
      return res.status(200).json([]);
    }
    res.json(hotels);
  } catch (err) {
    console.error('Erreur lors de la récupération des hôtels:', err);
    res.status(500).json({ error: 'Erreur serveur' });
  }
});

// 📋 GET PUBLIC - Lister toutes les chambres d'un hôtel (SANS authentification)
// ⚠️ IMPORTANT: Cette route DOIT être AVANT toutes les routes avec /:id ou /:hotelId
router.get('/rooms/public/hotel/:hotelId', async (req, res) => {
  try {
    console.log('✅ Requête publique pour les chambres de l\'hôtel:', req.params.hotelId);
    
    // Vérifier que l'hôtel existe
    const hotel = await Hotel.findById(req.params.hotelId);
    if (!hotel) {
      console.log('❌ Hôtel non trouvé:', req.params.hotelId);
      return res.status(404).json({ error: 'Hôtel non trouvé' });
    }
    
    // Récupérer TOUTES les chambres (disponibles et occupées)
    const rooms = await Room.find({ hotelId: req.params.hotelId });
    
    console.log(`✅ ${rooms.length} chambres trouvées pour l'hôtel ${hotel.name}`);
    res.json(rooms);
  } catch (err) {
    console.error('❌ Erreur lors de la récupération publique des chambres:', err);
    res.status(500).json({ error: 'Erreur serveur' });
  }
});

// ========== ROUTES PROTÉGÉES (AVEC AUTH) ==========

// Route protégée : Lister les hôtels de l'hôtelier connecté
router.get('/my-hotels', auth, async (req, res) => {
  try {
    const hotels = await Hotel.find({ ownerId: req.user.id });
    res.json(hotels);
  } catch (err) {
    res.status(500).json({ error: 'Erreur serveur' });
  }
});

// ✨ Ajouter un hôtel avec plusieurs images
router.post('/', auth, upload.array('images', 10), async (req, res) => {
  try {
    const { name, address, city, country, description, amenities } = req.body;

    // Récupérer les URLs des images uploadées
    const imageUrls = req.files ? req.files.map(file => file.path.trim()) : [];
    
    // La première image devient l'image principale
    const mainImage = imageUrls.length > 0 ? imageUrls[0] : null;
    
    // Les autres images sont les images secondaires
    const secondaryImages = imageUrls.slice(1);

    // Parse amenities si c'est une chaîne JSON
    const parsedAmenities = typeof amenities === 'string' 
      ? JSON.parse(amenities) 
      : amenities || [];

    const hotel = new Hotel({
      name,
      address,
      city,
      country,
      description,
      mainImage,
      images: secondaryImages,
      amenities: parsedAmenities,
      ownerId: req.user.id
    });

    await hotel.save();
    res.status(201).json(hotel);
  } catch (err) {
    console.error('Erreur lors de l\'ajout de l\'hôtel:', err);
    res.status(400).json({ error: err.message });
  }
});

// Route pour un hôtel spécifique
router.get('/:id', auth, async (req, res) => {
  try {
    const hotel = await Hotel.findOne({ _id: req.params.id, ownerId: req.user.id });
    if (!hotel) return res.status(404).json({ error: 'Hôtel non trouvé ou non autorisé' });
    res.json(hotel);
  } catch (err) {
    console.error('Erreur lors de la récupération de l\'hôtel:', err);
    res.status(500).json({ error: 'Erreur serveur' });
  }
});

router.put(
  "/:id",
  auth,
  upload.array("images", 10),
  updateHotel
);

router.delete('/:id', auth, async (req, res) => {
  try {
    const hotel = await Hotel.findOneAndDelete({ _id: req.params.id, ownerId: req.user.id });
    if (!hotel) return res.status(404).json({ error: 'Hôtel non trouvé ou non autorisé' });

    res.json({ message: 'Hôtel supprimé avec succès', hotel });
  } catch (err) {
    console.error('Erreur lors de la suppression de l\'hôtel:', err);
    res.status(500).json({ error: 'Erreur serveur' });
  }
});

// ========== ROUTES POUR LES CHAMBRES (PROTÉGÉES) ==========

// 📋 GET - Lister toutes les chambres d'un hôtel (AVEC authentification)
router.get('/:hotelId/rooms', auth, async (req, res) => {
  try {
    const hotel = await Hotel.findOne({ _id: req.params.hotelId, ownerId: req.user.id });
    if (!hotel) return res.status(404).json({ error: 'Hôtel non trouvé ou non autorisé' });
    
    const rooms = await Room.find({ hotelId: hotel._id });
    res.json(rooms);
  } catch (err) {
    console.error('Erreur lors de la récupération des chambres:', err);
    res.status(500).json({ error: 'Erreur serveur' });
  }
});

// ➕ POST - Ajouter une chambre
router.post('/:hotelId/rooms', auth, upload.array('images', 5), async (req, res) => {
  try {
    const hotel = await Hotel.findOne({ _id: req.params.hotelId, ownerId: req.user.id });
    if (!hotel) return res.status(404).json({ error: 'Hôtel non trouvé ou non autorisé' });

    const { number, type, price, capacity, description } = req.body;
    
    // Vérifier si le numéro de chambre existe déjà dans cet hôtel
    const existingRoom = await Room.findOne({ hotelId: hotel._id, number });
    if (existingRoom) {
      return res.status(400).json({ error: 'Ce numéro de chambre existe déjà dans cet hôtel' });
    }

    const imageUrls = req.files ? req.files.map(file => file.path.trim()) : [];

    const room = new Room({
      number,
      type,
      price: Number(price),
      capacity: capacity ? Number(capacity) : 2,
      description,
      hotelId: hotel._id,
      images: imageUrls
    });
    
    await room.save();
    res.status(201).json(room);
  } catch (err) {
    console.error('Erreur lors de l\'ajout de la chambre:', err);
    res.status(400).json({ error: err.message });
  }
});

// 📝 PUT - Modifier une chambre
router.put('/:hotelId/rooms/:roomId', auth, upload.array('images', 5), async (req, res) => {
  try {
    const hotel = await Hotel.findOne({ _id: req.params.hotelId, ownerId: req.user.id });
    if (!hotel) return res.status(404).json({ error: 'Hôtel non trouvé ou non autorisé' });

    const room = await Room.findOne({ _id: req.params.roomId, hotelId: hotel._id });
    if (!room) return res.status(404).json({ error: 'Chambre non trouvée' });

    const { number, type, price, capacity, description, isAvailable, keepExistingImages } = req.body;
    console.log("PUT rooms - hotelId:", req.params.hotelId, "roomId:", req.params.roomId);

    // Vérifier l'unicité du numéro si changé
    if (number && number !== room.number) {
      const existingRoom = await Room.findOne({ hotelId: hotel._id, number });
      if (existingRoom) {
        return res.status(400).json({ error: 'Ce numéro de chambre existe déjà dans cet hôtel' });
      }
    }

    // Gérer les images
    let newImages = [];
    if (keepExistingImages === 'true') {
      newImages = room.images; // Garder les images existantes
    }
    if (req.files && req.files.length > 0) {
      const uploadedImages = req.files.map(file => file.path.trim());
      newImages = [...newImages, ...uploadedImages]; // Ajouter les nouvelles
    }

    // Mettre à jour les champs
    if (number) room.number = number;
    if (type) room.type = type;
    if (price) room.price = Number(price);
    if (capacity) room.capacity = Number(capacity);
    if (description !== undefined) room.description = description;
    if (isAvailable !== undefined) room.isAvailable = isAvailable === 'true';
    room.images = newImages;

    await room.save();
    res.json(room);
  } catch (err) {
    console.error('Erreur lors de la modification de la chambre:', err);
    res.status(400).json({ error: err.message });
  }
});

// 🗑️ DELETE - Supprimer une chambre
router.delete('/:hotelId/rooms/:roomId', auth, async (req, res) => {
  try {
    const hotel = await Hotel.findOne({ _id: req.params.hotelId, ownerId: req.user.id });
    if (!hotel) return res.status(404).json({ error: 'Hôtel non trouvé ou non autorisé' });

    const room = await Room.findOneAndDelete({ _id: req.params.roomId, hotelId: hotel._id });
    if (!room) return res.status(404).json({ error: 'Chambre non trouvée' });

    res.json({ message: 'Chambre supprimée avec succès', room });
  } catch (err) {
    console.error('Erreur lors de la suppression de la chambre:', err);
    res.status(500).json({ error: 'Erreur serveur' });
  }
});

// 🔄 PATCH - Changer la disponibilité d'une chambre
router.patch('/:hotelId/rooms/:roomId/availability', auth, async (req, res) => {
  try {
    const hotel = await Hotel.findOne({ _id: req.params.hotelId, ownerId: req.user.id });
    if (!hotel) return res.status(404).json({ error: 'Hôtel non trouvé ou non autorisé' });

    const { isAvailable } = req.body;
    
    const room = await Room.findOneAndUpdate(
      { _id: req.params.roomId, hotelId: hotel._id },
      { isAvailable },
      { new: true }
    );
    
    if (!room) return res.status(404).json({ error: 'Chambre non trouvée' });

    res.json(room);
  } catch (err) {
    console.error('Erreur lors du changement de disponibilité:', err);
    res.status(500).json({ error: 'Erreur serveur' });
  }
});

module.exports = router;