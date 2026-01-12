const express = require('express');
const bodyParser = require('body-parser');
const cors = require('cors');

// Import routes
const petRoutes = require('./routes/pets');
const storeRoutes = require('./routes/store');
const userRoutes = require('./routes/users');

const app = express();
const PORT = process.env.PORT || 3000;

// Middleware
app.use(cors()); // Enable CORS for all origins
app.use(bodyParser.json()); // Parse JSON bodies
app.use(bodyParser.urlencoded({ extended: true })); // Parse URL-encoded bodies

// Request logging middleware
app.use((req, res, next) => {
  const timestamp = new Date().toISOString();
  console.log(`[${timestamp}] ${req.method} ${req.url}`);
  if (Object.keys(req.body).length > 0) {
    console.log('Body:', JSON.stringify(req.body, null, 2));
  }
  if (Object.keys(req.query).length > 0) {
    console.log('Query:', JSON.stringify(req.query, null, 2));
  }
  next();
});

// API Routes
app.use('/v2/pet', petRoutes);
app.use('/v2/store', storeRoutes);
app.use('/v2/user', userRoutes);

// Root endpoint
app.get('/', (req, res) => {
  res.json({
    message: 'Petstore Mock API Server',
    version: '1.0.0',
    endpoints: {
      pets: '/v2/pet',
      store: '/v2/store',
      users: '/v2/user'
    },
    documentation: 'See README.md for available endpoints'
  });
});

// Health check endpoint
app.get('/health', (req, res) => {
  res.json({
    status: 'healthy',
    timestamp: new Date().toISOString()
  });
});

// 404 handler
app.use((req, res) => {
  res.status(404).json({
    code: 404,
    type: "error",
    message: "Endpoint not found"
  });
});

// Error handler
app.use((err, req, res, next) => {
  console.error('Error:', err);
  res.status(500).json({
    code: 500,
    type: "error",
    message: err.message || "Internal server error"
  });
});

// Start server
app.listen(PORT, () => {
  console.log('='.repeat(50));
  console.log('🐾 Petstore Mock API Server');
  console.log('='.repeat(50));
  console.log(`Server running on: http://localhost:${PORT}`);
  console.log(`API base URL: http://localhost:${PORT}/v2`);
  console.log(`Health check: http://localhost:${PORT}/health`);
  console.log('='.repeat(50));
  console.log('Available endpoints:');
  console.log('  - Pets:  /v2/pet');
  console.log('  - Store: /v2/store');
  console.log('  - Users: /v2/user');
  console.log('='.repeat(50));
  console.log('Press Ctrl+C to stop the server');
  console.log('='.repeat(50));
});

module.exports = app;