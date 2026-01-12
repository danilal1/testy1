const express = require('express');
const router = express.Router();
const storage = require('../data/storage');

// GET /v2/store/inventory - Get inventory
router.get('/inventory', (req, res) => {
  const inventory = storage.getInventory();
  res.json(inventory);
});

// POST /v2/store/order - Place an order
router.post('/order', (req, res) => {
  const order = req.body;
  
  // Basic validation
  if (!order.petId || !order.quantity) {
    return res.status(400).json({
      code: 400,
      type: "error",
      message: "Invalid input: petId and quantity are required"
    });
  }

  // Check if pet exists
  const pet = storage.getPet(order.petId);
  if (!pet) {
    return res.status(404).json({
      code: 404,
      type: "error",
      message: "Pet not found"
    });
  }

  const newOrder = storage.createOrder(order);
  res.status(201).json(newOrder);
});

// GET /v2/store/order/:orderId - Get order by ID
router.get('/order/:orderId', (req, res) => {
  const orderId = parseInt(req.params.orderId);
  
  if (isNaN(orderId) || orderId < 1 || orderId > 10) {
    return res.status(400).json({
      code: 400,
      type: "error",
      message: "Invalid ID supplied"
    });
  }

  const order = storage.getOrder(orderId);
  
  if (!order) {
    return res.status(404).json({
      code: 404,
      type: "error",
      message: "Order not found"
    });
  }

  res.json(order);
});

// DELETE /v2/store/order/:orderId - Delete order by ID
router.delete('/order/:orderId', (req, res) => {
  const orderId = parseInt(req.params.orderId);
  
  if (isNaN(orderId) || orderId < 1) {
    return res.status(400).json({
      code: 400,
      type: "error",
      message: "Invalid ID supplied"
    });
  }

  const deleted = storage.deleteOrder(orderId);
  
  if (!deleted) {
    return res.status(404).json({
      code: 404,
      type: "error",
      message: "Order not found"
    });
  }

  res.status(200).json({
    code: 200,
    type: "success",
    message: "Order deleted"
  });
});

module.exports = router;