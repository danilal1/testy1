// In-memory storage for mock data
class Storage {
  constructor() {
    this.pets = new Map();
    this.orders = new Map();
    this.users = new Map();
    this.petIdCounter = 1;
    this.orderIdCounter = 1;
    
    // Initialize with some sample data
    this.initializeSampleData();
  }

  initializeSampleData() {
    // Sample pet
    this.pets.set(1, {
      id: 1,
      name: "Doggie",
      category: { id: 1, name: "Dogs" },
      photoUrls: ["https://example.com/dog.jpg"],
      tags: [{ id: 1, name: "friendly" }],
      status: "available"
    });
    this.petIdCounter = 2;

    // Sample user
    this.users.set("testuser", {
      id: 1,
      username: "testuser",
      firstName: "Test",
      lastName: "User",
      email: "test@example.com",
      password: "password123",
      phone: "1234567890",
      userStatus: 1
    });

    // Sample order
    this.orders.set(1, {
      id: 1,
      petId: 1,
      quantity: 1,
      shipDate: new Date().toISOString(),
      status: "placed",
      complete: false
    });
    this.orderIdCounter = 2;
  }

  // Pet operations
  createPet(pet) {
    const id = pet.id || this.petIdCounter++;
    const newPet = { ...pet, id };
    this.pets.set(id, newPet);
    return newPet;
  }

  getPet(id) {
    return this.pets.get(parseInt(id));
  }

  updatePet(pet) {
    if (!pet.id || !this.pets.has(pet.id)) {
      return null;
    }
    this.pets.set(pet.id, pet);
    return pet;
  }

  deletePet(id) {
    return this.pets.delete(parseInt(id));
  }

  findPetsByStatus(status) {
    const statusArray = Array.isArray(status) ? status : [status];
    return Array.from(this.pets.values()).filter(pet => 
      statusArray.includes(pet.status)
    );
  }

  findPetsByTags(tags) {
    const tagArray = Array.isArray(tags) ? tags : [tags];
    return Array.from(this.pets.values()).filter(pet => 
      pet.tags && pet.tags.some(tag => tagArray.includes(tag.name))
    );
  }

  // Order operations
  createOrder(order) {
    const id = order.id || this.orderIdCounter++;
    const newOrder = { 
      ...order, 
      id,
      shipDate: order.shipDate || new Date().toISOString()
    };
    this.orders.set(id, newOrder);
    return newOrder;
  }

  getOrder(id) {
    return this.orders.get(parseInt(id));
  }

  deleteOrder(id) {
    return this.orders.delete(parseInt(id));
  }

  getInventory() {
    const inventory = {};
    Array.from(this.pets.values()).forEach(pet => {
      const status = pet.status || "unknown";
      inventory[status] = (inventory[status] || 0) + 1;
    });
    return inventory;
  }

  // User operations
  createUser(user) {
    this.users.set(user.username, user);
    return user;
  }

  createUsersWithArray(users) {
    users.forEach(user => this.users.set(user.username, user));
    return users;
  }

  getUser(username) {
    return this.users.get(username);
  }

  updateUser(username, user) {
    if (!this.users.has(username)) {
      return null;
    }
    this.users.set(username, { ...user, username });
    return this.users.get(username);
  }

  deleteUser(username) {
    return this.users.delete(username);
  }

  loginUser(username, password) {
    const user = this.users.get(username);
    if (user && user.password === password) {
      return { token: `mock-token-${Date.now()}`, user };
    }
    return null;
  }

  // Clear all data (useful for testing)
  clear() {
    this.pets.clear();
    this.orders.clear();
    this.users.clear();
    this.petIdCounter = 1;
    this.orderIdCounter = 1;
    this.initializeSampleData();
  }
}

// Export singleton instance
module.exports = new Storage();