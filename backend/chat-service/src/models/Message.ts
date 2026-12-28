import mongoose from "mongoose";

const MessageSchema = new mongoose.Schema({
  // The existing chat page allows a display name and a free-form room key.
  // Keep those values while allowing authenticated clients to include senderId.
  sender: { type: String },
  senderId: { type: mongoose.Schema.Types.ObjectId, ref: "User" },
  content: { type: String, required: true },
  projectId: { type: String, required: true },
  createdAt: { type: Date, default: Date.now },
  /*
  // extra componets 
  type: { type: String, enum: ["text", "image", "file"], default: "text" },
  isDeleted: { type: Boolean, default: false },
  editedAt: { type: Date },
  reactions: [{
    userId: { type: mongoose.Schema.Types.ObjectId, ref: "User" },
    emoji: String
  }],
  */
});

// Indexes for performance
MessageSchema.index({ projectId: 1, createdAt: -1 });
MessageSchema.index({ senderId: 1 });

export const Message = mongoose.model("Message", MessageSchema);

export type MessageProps = {
  sender?: string;
  senderId?: string;
  content: string;
  projectId: string;
  createdAt: string;
}
