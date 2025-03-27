import mongoose from "mongoose";

const uri = "mongodb://mongo:27017/solidwaffle"

const connectDB = async () => {
  try {
    await mongoose.connect(uri);
    console.log("🔥 MongoDB Connected");
  } catch (err) {
    console.error("❌ MongoDB Connection Failed:", err);
    process.exit(1);
  }
};

export default connectDB;
