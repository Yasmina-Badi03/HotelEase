const Review = require('../models/Review');
const Hotel = require('../models/Hotel');
const mongoose = require('mongoose');

exports.createReview = async (req, res) => {
    try {
        const { hotelId, rating, comment } = req.body;
        const clientId = req.user.id; // From authMiddleware

        if (!hotelId || !rating) {
            return res.status(400).json({ message: 'Hotel ID and rating are required' });
        }

        const review = new Review({
            clientId,
            hotelId,
            rating,
            comment
        });

        await review.save();

        // Update Hotel stats
        const stats = await Review.aggregate([
            { $match: { hotelId: new mongoose.Types.ObjectId(hotelId) } },
            {
                $group: {
                    _id: '$hotelId',
                    averageRating: { $avg: '$rating' },
                    count: { $sum: 1 }
                }
            }
        ]);

        if (stats.length > 0) {
            await Hotel.findByIdAndUpdate(hotelId, {
                rating: Math.round(stats[0].averageRating * 10) / 10,
                reviewCount: stats[0].count
            });
        }

        res.status(201).json(review);
    } catch (error) {
        console.error('Error creating review:', error);
        res.status(500).json({ message: 'Server error', error: error.message });
    }
};

exports.getHotelReviews = async (req, res) => {
    try {
        const { hotelId } = req.params;

        const reviews = await Review.find({ hotelId })
            .populate('clientId', 'firstName lastName email role phone') // Populate fields required by frontend User model
            .sort({ createdAt: -1 });

        res.json(reviews);
    } catch (error) {
        console.error('Error fetching reviews:', error);
        res.status(500).json({ message: 'Server error', error: error.message });
    }
};
