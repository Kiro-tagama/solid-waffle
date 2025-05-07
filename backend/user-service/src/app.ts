import express from 'express';
import cors from 'cors';
import bodyParser from 'body-parser';
import dotenv from 'dotenv';
import jwt from 'jsonwebtoken';
import { OAuth2Client } from 'google-auth-library';
import { Strategy as GoogleStrategy } from 'passport-google-oauth20';
import passport from 'passport';

// Carregar variáveis de ambiente
dotenv.config();

const app = express();
const port = process.env.PORT || 3001;

// Configuração do JWT
const JWT_SECRET = process.env.JWT_SECRET || 'your-secret-key';
const GOOGLE_CLIENT_ID = process.env.GOOGLE_CLIENT_ID;
const GOOGLE_CLIENT_SECRET = process.env.GOOGLE_CLIENT_SECRET;

// Middleware
app.use(cors());
app.use(bodyParser.json());
app.use(passport.initialize());

// Configuração do Passport com Google OAuth
passport.use(new GoogleStrategy({
  clientID: GOOGLE_CLIENT_ID!,
  clientSecret: GOOGLE_CLIENT_SECRET!,
  callbackURL: "/auth/google/callback"
},
  async (accessToken, refreshToken, profile, done) => {
    try {
      // Aqui você pode implementar a lógica para salvar ou atualizar o usuário no banco de dados
      const user = {
        id: profile.id,
        email: profile.emails?.[0].value,
        name: profile.displayName
      };
      return done(null, user);
    } catch (error) {
      return done(error as Error);
    }
  }
));

// Middleware para verificar JWT
const authenticateJWT = (req: express.Request, res: express.Response, next: express.NextFunction) => {
  const authHeader = req.headers.authorization;

  if (authHeader) {
    const token = authHeader.split(' ')[1];

    jwt.verify(token, JWT_SECRET, (err: any, user: any) => {
      if (err) {
        return res.sendStatus(403);
      }
      req.user = user;
      next();
    });
  } else {
    res.sendStatus(401);
  }
};

// Rotas de autenticação
app.get('/auth/google',
  passport.authenticate('google', { scope: ['profile', 'email'] })
);

app.get('/auth/google/callback',
  passport.authenticate('google', { session: false }),
  (req: any, res) => {
    const token = jwt.sign({ user: req.user }, JWT_SECRET, { expiresIn: '1h' });
    res.json({ token });
  }
);

// Rota protegida de exemplo
app.get('/profile', authenticateJWT, (req: any, res) => {
  res.json({ user: req.user });
});

// Rota de health check
app.get('/', (req, res) => {
  res.send('User Service is running');
});

// Inicia o servidor
app.listen(port, () => {
  console.log(`User service is running on port ${port}`);
});
