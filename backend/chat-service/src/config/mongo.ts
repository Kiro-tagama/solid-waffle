import mongoose from "mongoose";

const mongoUri = process.env.MONGO_URI || "mongodb://localhost:27017/chat";

export async function connectMongo() {
    try {
        await mongoose.connect(mongoUri, {
            dbName: "chat_service",
        });
        console.log("🟢 Connected to MongoDB");
    } catch (error) {
        console.error("🔴 MongoDB connection error:", error);
        process.exit(1);
    }
}
