import dotenv from 'dotenv';
import { afterAll, beforeAll } from '@jest/globals';

// Carrega as variáveis de ambiente do arquivo .env.test
dotenv.config({ path: '.env.test' });

// Configurações padrão para testes
process.env.NODE_ENV = 'test';
process.env.JWT_SECRET = 'test-secret-key';

// Usa o mesmo MongoDB mas com um banco de dados de teste
process.env.MONGODB_TEST_URI = process.env.MONGODB_TEST_URI || 'mongodb://localhost:27017/user-service-test';

// Limpa o banco de dados antes de cada teste
beforeAll(async () => {
    // Aqui você pode adicionar código para limpar o banco de dados antes dos testes
    // Por exemplo, usando mongoose.connection.dropDatabase()
});

// Limpa o banco de dados após todos os testes
afterAll(async () => {
    // Aqui você pode adicionar código para limpar o banco de dados após os testes
    // Por exemplo, usando mongoose.connection.dropDatabase()
});
