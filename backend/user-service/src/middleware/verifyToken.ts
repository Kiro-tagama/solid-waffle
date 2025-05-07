// middleware/verifyToken.ts
import jwt from "jsonwebtoken";

export function verifyToken(req, res, next) {
    const token = req.headers.authorization?.split(" ")[1];
    if (!token) return res.status(401).json({ message: "Token required" });

    try {
        const payload = jwt.verify(token, process.env.JWT_SECRET || "the best token");
        req.user = payload;
        next();
    } catch {
        res.status(403).json({ message: "Invalid token" });
    }
}
