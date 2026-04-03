const mongoose = require('mongoose');
const { Schema } = mongoose;

const userSchema = new Schema({
  firstName: { type: String, required: true },
  lastName: { type: String, required: true },
  email: { type: String, required: true, unique: true },
  phone: String,
  password: { type: String, required: true },
  role: { 
    type: String,
    enum: ['client', 'hotelier', 'admin'],
    default: 'client',
    required: true,
  }
}, { timestamps: true });

const User = mongoose.model('User', userSchema);

module.exports = { User };
