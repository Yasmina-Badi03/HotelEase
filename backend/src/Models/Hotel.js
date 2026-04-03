const mongoose = require('mongoose');
const { Schema } = mongoose;

const hotelSchema = new Schema({
  name: { type: String, required: true },
  address: { type: String, required: true },
  city: { type: String, required: true },
  country: { type: String, required: true },
  mainImage: {
    type: String,
    trim: true
  },
  images: [{
    type: String,
    trim: true
  }],
  description: {
    type: String,
    maxlength: 1000
  },
  amenities: [{ type: String, enum: ['wifi', 'pool', 'gym', 'spa', 'restaurant', 'bar', 'parking', 'pet-friendly'] }],
  ownerId: {
    type: Schema.Types.ObjectId,
    ref: 'User',
    required: true
  },
  rating: { type: Number, min: 0, max: 5, default: 0 },
  reviewCount: { type: Number, default: 0 }
}, { timestamps: true });
hotelSchema.pre('save', function (next) {
  if (this.images && Array.isArray(this.images)) {
    this.images = [...new Set(this.images.filter(img => img && img.trim() !== ''))];
  }
  next();
});
module.exports = mongoose.models.Hotel || mongoose.model('Hotel', hotelSchema);



