const mongoose = require('mongoose');
const { Schema } = mongoose;

const roomSchema = new Schema({
  number: { type: String, required: true }, 
  type: { 
    type: String, 
    enum: ['simple', 'double', 'twin', 'triple', 'suite', 'with-view'],
    required: true 
  },
  price: { type: Number, required: true },
  images: [{
    type: String,
    trim: true
  }],

  capacity: { type: Number, min: 1, max: 4, default: 2 },
  hotelId: { 
    type: Schema.Types.ObjectId, 
    ref: 'Hotel', 
    required: true 
  },
  description: {
    type: String,
    maxlength: 200
  },

  
  isAvailable: { type: Boolean, default: true } 
}, { timestamps: true });

module.exports = mongoose.model('Room', roomSchema);





