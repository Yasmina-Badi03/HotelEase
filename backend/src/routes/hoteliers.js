const express = require('express');
const router = express.Router();
const { User } = require('../Models/User');
const bcrypt = require('bcryptjs');

// Lister tous les hôteliers
router.get('/', async (req, res) => {
  try {
    const hoteliers = await User.find({ role: 'hotelier' });
    res.json(hoteliers);
  } catch (err) {
    res.status(500).json({ message: err.message });
  }
});

// Ajouter un hôtelier
router.post('/', async (req, res) => {
  try {
    const { firstName, lastName, email, phone, password } = req.body;

    // Vérifier si l'email existe déjà
    const existingUser = await User.findOne({ email });
    if (existingUser) {
      return res.status(400).json({ message: "Cet email est déjà utilisé" });
    }

    const hashedPassword = await bcrypt.hash(password, 10);

    const newUser = new User({
      firstName,
      lastName,
      email,
      phone,
      password: hashedPassword,
      role: 'hotelier'
    });

    await newUser.save();

    res.status(201).json({ message: "Hotelier créé", user: newUser });
  } catch (err) {
    res.status(400).json({ message: err.message });
  }
});


router.put('/:id', async (req, res) => {
  try {
    const { firstName, lastName, email, phone } = req.body;  

    
    if (email) {
      const existingUser = await User.findOne({ 
        email, 
        _id: { $ne: req.params.id }  
      });
      
      if (existingUser) {
        return res.status(400).json({ message: "Cet email est déjà utilisé par un autre utilisateur" });
      }
    }

    
    const updateData = {};
    if (firstName !== undefined) updateData.firstName = firstName;
    if (lastName !== undefined) updateData.lastName = lastName;
    if (email !== undefined) updateData.email = email;  
    if (phone !== undefined) updateData.phone = phone;

    const updated = await User.findByIdAndUpdate(
      req.params.id,
      updateData,
      { new: true, runValidators: true }  
    );

    if (!updated) {
      return res.status(404).json({ message: "Hôtelier non trouvé" });
    }

    res.json(updated);
  } catch (err) {
    res.status(400).json({ message: err.message });
  }
});

// Supprimer un hôtelier
router.delete('/:id', async (req, res) => {
  try {
    const deleted = await User.findByIdAndDelete(req.params.id);
    
    if (!deleted) {
      return res.status(404).json({ message: "Hôtelier non trouvé" });
    }
    
    res.json({ message: "Hotelier supprimé" });
  } catch (err) {
    res.status(400).json({ message: err.message });
  }
});

module.exports = router;