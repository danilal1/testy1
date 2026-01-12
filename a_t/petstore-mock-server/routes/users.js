const express = require('express');
const router = express.Router();
const storage = require('../data/storage');

// POST /v2/user - Create user
router.post('/', (req, res) => {
  const user = req.body;
  
  // Basic validation
  if (!user.username) {
    return res.status(400).json({
      code: 400,
      type: "error",
      message: "Invalid input: username is required"
    });
  }

  // Check if user already exists
  if (storage.getUser(user.username)) {
    return res.status(400).json({
      code: 400,
      type: "error",
      message: "User already exists"
    });
  }

  const newUser = storage.createUser(user);
  res.status(201).json({
    code: 201,
    type: "success",
    message: "User created successfully"
  });
});

// POST /v2/user/createWithArray - Create users with array
router.post('/createWithArray', (req, res) => {
  const users = req.body;
  
  if (!Array.isArray(users)) {
    return res.status(400).json({
      code: 400,
      type: "error",
      message: "Invalid input: array of users expected"
    });
  }

  storage.createUsersWithArray(users);
  res.status(201).json({
    code: 201,
    type: "success",
    message: "Users created successfully"
  });
});

// POST /v2/user/createWithList - Create users with list
router.post('/createWithList', (req, res) => {
  const users = req.body;
  
  if (!Array.isArray(users)) {
    return res.status(400).json({
      code: 400,
      type: "error",
      message: "Invalid input: list of users expected"
    });
  }

  storage.createUsersWithArray(users);
  res.status(201).json({
    code: 201,
    type: "success",
    message: "Users created successfully"
  });
});

// GET /v2/user/login - User login
router.get('/login', (req, res) => {
  const { username, password } = req.query;
  
  if (!username || !password) {
    return res.status(400).json({
      code: 400,
      type: "error",
      message: "Invalid username/password supplied"
    });
  }

  const result = storage.loginUser(username, password);
  
  if (!result) {
    return res.status(400).json({
      code: 400,
      type: "error",
      message: "Invalid username/password supplied"
    });
  }

  res.set('X-Rate-Limit', '5000');
  res.set('X-Expires-After', new Date(Date.now() + 3600000).toISOString());
  res.json({
    code: 200,
    type: "success",
    message: `logged in user session:${result.token}`
  });
});

// GET /v2/user/logout - User logout
router.get('/logout', (req, res) => {
  res.json({
    code: 200,
    type: "success",
    message: "User logged out successfully"
  });
});

// GET /v2/user/:username - Get user by username
router.get('/:username', (req, res) => {
  const username = req.params.username;
  
  const user = storage.getUser(username);
  
  if (!user) {
    return res.status(404).json({
      code: 404,
      type: "error",
      message: "User not found"
    });
  }

  res.json(user);
});

// PUT /v2/user/:username - Update user
router.put('/:username', (req, res) => {
  const username = req.params.username;
  const userData = req.body;
  
  const updatedUser = storage.updateUser(username, userData);
  
  if (!updatedUser) {
    return res.status(404).json({
      code: 404,
      type: "error",
      message: "User not found"
    });
  }

  res.json({
    code: 200,
    type: "success",
    message: "User updated successfully"
  });
});

// DELETE /v2/user/:username - Delete user
router.delete('/:username', (req, res) => {
  const username = req.params.username;
  
  const deleted = storage.deleteUser(username);
  
  if (!deleted) {
    return res.status(404).json({
      code: 404,
      type: "error",
      message: "User not found"
    });
  }

  res.status(200).json({
    code: 200,
    type: "success",
    message: "User deleted successfully"
  });
});

module.exports = router;