const mongoose = require('mongoose');
const { Schema } = mongoose;

const reviewSchema = new Schema({
  clientId: {
    type: Schema.Types.ObjectId,
    ref: 'User',
    required: true
  },
  hotelId: {
    type: Schema.Types.ObjectId,
    ref: 'Hotel',
    required: true
  },
  rating: {
    type: Number,
    min: 1,
    max: 5,
    required: true
  },
  comment: { type: String, maxlength: 500 },
  date: { type: Date, default: Date.now }
}, { timestamps: true });

reviewSchema.index({ clientId: 1, hotelId: 1 }, { unique: true });

module.exports = mongoose.model('Review', reviewSchema);