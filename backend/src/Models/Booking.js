const mongoose = require('mongoose');
const { Schema } = mongoose;

const bookingSchema = new Schema({
  clientId: { 
    type: Schema.Types.ObjectId,
    ref: 'User',
    required: true 
  },
  roomId: { 
    type: Schema.Types.ObjectId, 
    ref: 'Room', 
    required: true 
  },
  hotelId: { 
    type: Schema.Types.ObjectId, 
    ref: 'Hotel', 
    required: true 
  },
  reservationDate: { type: Date, default: Date.now },
  startDate: { type: Date, required: true },
  endDate: { type: Date, required: true },
  numberOfNights: { type: Number, required: true },
  numberOfGuests: { type: Number, min: 1, default: 1 },
  totalPrice: { type: Number, required: true },
  status: { 
    type: String, 
    enum: ['confirmed', 'cancelled', 'completed', 'pending'], 
    default: 'pending' 
  }
}, { timestamps: true });

module.exports = mongoose.model('Booking', bookingSchema);



