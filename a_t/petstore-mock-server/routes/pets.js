const express = require('express');
const router = express.Router();
const storage = require('../data/storage');

// POST /v2/pet - Create a new pet
router.post('/', (req, res) => {
  const pet = req.body;
  
  // Basic validation
  if (!pet.name || !pet.photoUrls) {
    return res.status(400).json({
      code: 400,
      type: "error",
      message: "Invalid input: name and photoUrls are required"
    });
  }

  const newPet = storage.createPet(pet);
  res.status(201).json(newPet);
});

// GET /v2/pet/:petId - Get pet by ID
router.get('/:petId', (req, res) => {
  const petId = parseInt(req.params.petId);
  
  if (isNaN(petId)) {
    return res.status(400).json({
      code: 400,
      type: "error",
      message: "Invalid ID supplied"
    });
  }

  const pet = storage.getPet(petId);
  
  if (!pet) {
    return res.status(404).json({
      code: 404,
      type: "error",
      message: "Pet not found"
    });
  }

  res.json(pet);
});

// PUT /v2/pet - Update an existing pet
router.put('/', (req, res) => {
  const pet = req.body;
  
  if (!pet.id) {
    return res.status(400).json({
      code: 400,
      type: "error",
      message: "Invalid input: id is required"
    });
  }

  const updatedPet = storage.updatePet(pet);
  
  if (!updatedPet) {
    return res.status(404).json({
      code: 404,
      type: "error",
      message: "Pet not found"
    });
  }

  res.json(updatedPet);
});

// DELETE /v2/pet/:petId - Delete a pet
router.delete('/:petId', (req, res) => {
  const petId = parseInt(req.params.petId);
  
  if (isNaN(petId)) {
    return res.status(400).json({
      code: 400,
      type: "error",
      message: "Invalid ID supplied"
    });
  }

  const deleted = storage.deletePet(petId);
  
  if (!deleted) {
    return res.status(404).json({
      code: 404,
      type: "error",
      message: "Pet not found"
    });
  }

  res.status(200).json({
    code: 200,
    type: "success",
    message: "Pet deleted"
  });
});

// GET /v2/pet/findByStatus - Find pets by status
router.get('/findByStatus', (req, res) => {
  const status = req.query.status;
  
  if (!status) {
    return res.status(400).json({
      code: 400,
      type: "error",
      message: "Status parameter is required"
    });
  }

  const pets = storage.findPetsByStatus(status);
  res.json(pets);
});

// GET /v2/pet/findByTags - Find pets by tags
router.get('/findByTags', (req, res) => {
  const tags = req.query.tags;
  
  if (!tags) {
    return res.status(400).json({
      code: 400,
      type: "error",
      message: "Tags parameter is required"
    });
  }

  const pets = storage.findPetsByTags(tags);
  res.json(pets);
});

// POST /v2/pet/:petId - Update a pet with form data
router.post('/:petId', (req, res) => {
  const petId = parseInt(req.params.petId);
  const { name, status } = req.body;
  
  if (isNaN(petId)) {
    return res.status(400).json({
      code: 400,
      type: "error",
      message: "Invalid ID supplied"
    });
  }

  const pet = storage.getPet(petId);
  
  if (!pet) {
    return res.status(404).json({
      code: 404,
      type: "error",
      message: "Pet not found"
    });
  }

  if (name) pet.name = name;
  if (status) pet.status = status;
  
  const updatedPet = storage.updatePet(pet);
  res.json(updatedPet);
});

// POST /v2/pet/:petId/uploadImage - Upload an image (stub)
router.post('/:petId/uploadImage', (req, res) => {
  const petId = parseInt(req.params.petId);
  
  if (isNaN(petId)) {
    return res.status(400).json({
      code: 400,
      type: "error",
      message: "Invalid ID supplied"
    });
  }

  const pet = storage.getPet(petId);
  
  if (!pet) {
    return res.status(404).json({
      code: 404,
      type: "error",
      message: "Pet not found"
    });
  }

  // Mock response for image upload
  res.json({
    code: 200,
    type: "success",
    message: "Image uploaded successfully (mock)"
  });
});

module.exports = router;