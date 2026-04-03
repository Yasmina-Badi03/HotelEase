
const Hotel = require('../Models/Hotel');
const Room = require('../Models/Room');

exports.getHotelWithRooms = async (req, res) => {
  try {
    const hotel = await Hotel.findById(req.params.id);
    if (!hotel) return res.status(404).json({ message: 'Hôtel non trouvé' });

    const rooms = await Room.find({ hotelId: hotel._id });
    res.json({ ...hotel.toObject(), rooms });
  } catch (err) {
    console.error(err);
    
    res.status(500).json({ message: 'Erreur serveur' });
  }
};
exports.updateHotel = async (req, res) => {
  try {
    const hotel = await Hotel.findById(req.params.id);
    if (!hotel) return res.status(404).json({ message: "Hotel not found" });

    if (hotel.ownerId.toString() !== req.user.id)
      return res.status(403).json({ message: "Unauthorized" });

    hotel.name = req.body.name;
    hotel.address = req.body.address;
    hotel.city = req.body.city;
    hotel.country = req.body.country;
    hotel.description = req.body.description;
    hotel.amenities = typeof req.body.amenities === 'string'
      ? JSON.parse(req.body.amenities)
      : req.body.amenities || [];

    if (req.files?.length) {
      hotel.images = req.files.map(f => f.path);
      hotel.mainImage = hotel.images[0];
    }

    await hotel.save();
    res.json(hotel);
  } catch (err) {
    console.error('Erreur updateHotel:', err);
    res.status(500).json({ message: 'Erreur serveur' });
  }
};


