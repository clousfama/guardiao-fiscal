# Guardião Fiscal - Sistema de Fiscalização de Notas Fiscais

## Descrição
Sistema desenvolvido em Spring Boot para fiscalização automatizada de notas fiscais, utilizando o padrão Strategy para implementação de regras de verificação.

## 🚀 Melhorias Implementadas

### ✅ Segurança
- **Spring Security** configurado com autenticação básica
- Usuários padrão:
  - `admin/admin123` (role: ADMIN)
  - `auditor/auditor123` (role: AUDITOR)
- Endpoints protegidos por autenticação
- Endpoints públicos: `/actuator/**`, `/h2-console/**`, `/api/public/**`

### ✅ Validações
- **Bean Validation** implementado nos DTOs
- Validação customizada de CNPJ com algoritmo completo
- Validações de entrada:
  - CNPJ obrigatório e válido
  - Valor obrigatório e positivo
  - Data de emissão obrigatória e não futura

### ✅ Testes Unitários
- Testes para validador de CNPJ
- Testes para Motor de Regras Service
- Testes para Fiscalização Service
- Testes para Controllers (com Spring Security)
- Cobertura das principais funcionalidades

### ✅ Sistema de Logs
- **SLF4J/Logback** substituindo System.out.println
- Configuração por profiles (dev/prod)
- Logs estruturados com níveis apropriados
- Rotação de logs automática

### ✅ Tratamento Global de Exceções
- **@ControllerAdvice** para captura global de exceções
- Respostas padronizadas de erro
- Tratamento específico para erros de validação
- Logs de erro estruturados

### ✅ Configuração de Profiles
- **Profile DEV**: Logs detalhados, banco em memória, SQL visível
- **Profile PROD**: Logs otimizados, configurações de produção
- Variáveis de ambiente para configurações sensíveis

## 🛠️ Tecnologias Utilizadas

- **Java 17**
- **Spring Boot 3.2.5**
- **Spring Security**
- **Spring Data JPA**
- **Bean Validation**
- **SQLite** (banco de dados)
- **Lombok** (redução de boilerplate)
- **SLF4J/Logback** (logging)
- **JUnit 5** (testes)
- **Mockito** (mocks para testes)

## 🚀 Como Executar

### Pré-requisitos
- Java 17+
- Maven 3.6+

### Executando em Desenvolvimento
```bash
# Compilar o projeto
mvn clean compile

# Executar testes
mvn test

# Executar aplicação (profile dev)
mvn spring-boot:run -Dspring-boot.run.profiles=dev

# Ou definir profile via variável de ambiente
export SPRING_PROFILES_ACTIVE=dev
mvn spring-boot:run
```

### Executando em Produção
```bash
# Compilar e gerar JAR
mvn clean package

# Executar com profile de produção
java -jar target/guardiao-fiscal-novo-0.0.1-SNAPSHOT.jar --spring.profiles.active=prod

# Ou com variáveis de ambiente
export SPRING_PROFILES_ACTIVE=prod
export ADMIN_USER=meuadmin
export ADMIN_PASSWORD=minhasenhasegura
export SERVER_PORT=8080
java -jar target/guardiao-fiscal-novo-0.0.1-SNAPSHOT.jar
```

## 📋 Endpoints da API

### Notas Fiscais
- `POST /notas-fiscais` - Criar nova nota fiscal (requer autenticação)
- `GET /notas-fiscais` - Listar todas as notas fiscais (requer autenticação)
- `GET /notas-fiscais/{id}` - Buscar nota fiscal por ID (requer autenticação)

### Fiscalização
- `POST /fiscalizacao/executar/{id}` - Executar fiscalização em nota específica (requer autenticação)

### Monitoramento
- `GET /actuator/health` - Status da aplicação (público)
- `GET /actuator/info` - Informações da aplicação (público)

## 🔐 Autenticação

A API utiliza **HTTP Basic Authentication**. Inclua as credenciais no header:

```bash
# Exemplo com curl
curl -u admin:admin123 http://localhost:8080/notas-fiscais

# Exemplo com header Authorization
curl -H "Authorization: Basic YWRtaW46YWRtaW4xMjM=" http://localhost:8080/notas-fiscais
```

## 📊 Exemplo de Uso

### Criar Nota Fiscal
```bash
curl -X POST http://localhost:8080/notas-fiscais \
  -u admin:admin123 \
  -H "Content-Type: application/json" \
  -d '{
    "cnpjEmissor": "11.222.333/0001-81",
    "cnpjDestinatario": "44.555.666/0001-99",
    "valor": 1500.00,
    "dataEmissao": "2024-08-08"
  }'
```

### Resposta de Erro de Validação
```json
{
  "timestamp": "2024-08-08T10:30:00",
  "status": 400,
  "error": "Validation Failed",
  "message": "Dados de entrada inválidos",
  "path": "/notas-fiscais",
  "validationErrors": {
    "cnpjEmissor": "CNPJ do emissor deve ser válido",
    "valor": "Valor deve ser maior que zero"
  }
}
```

## 📁 Estrutura do Projeto

```
src/
├── main/
│   ├── java/
│   │   └── br/gov/mg/sefaz/guardiaofiscal/
│   │       ├── config/          # Configurações (Security, etc.)
│   │       ├── controller/      # Controllers REST
│   │       ├── dto/            # Data Transfer Objects
│   │       ├── exception/      # Tratamento de exceções
│   │       ├── mapper/         # Mapeadores DTO <-> Entity
│   │       ├── model/          # Entidades JPA
│   │       ├── repository/     # Repositórios Spring Data
│   │       ├── rules/          # Motor de regras e strategies
│   │       ├── service/        # Serviços de negócio
│   │       └── validation/     # Validadores customizados
│   └── resources/
│       ├── application-dev.yml  # Configurações de desenvolvimento
│       ├── application-prod.yml # Configurações de produção
│       └── logback-spring.xml   # Configuração de logs
└── test/
    └── java/                   # Testes unitários
```

## 🔧 Configurações Importantes

### Variáveis de Ambiente (Produção)
- `SPRING_PROFILES_ACTIVE`: Profile ativo (dev/prod)
- `ADMIN_USER`: Nome do usuário administrador
- `ADMIN_PASSWORD`: Senha do usuário administrador
- `SERVER_PORT`: Porta do servidor (padrão: 8080)

### Logs
- **Desenvolvimento**: Console + arquivo `logs/guardiao-fiscal-dev.log`
- **Produção**: Apenas arquivo `logs/guardiao-fiscal-prod.log`
- Rotação automática por tamanho e tempo

## 🧪 Executando Testes

```bash
# Todos os testes
mvn test

# Testes específicos
mvn test -Dtest="CNPJValidatorTest"

# Testes unitários apenas (sem integração)
mvn test -Dtest="CNPJValidatorTest,MotorDeRegrasServiceTest,FiscalizacaoServiceTest"
```

## 📈 Próximos Passos

- [ ] Implementar cache para consultas frequentes
- [ ] Adicionar métricas com Micrometer
- [ ] Implementar auditoria de operações
- [ ] Adicionar documentação OpenAPI/Swagger
- [ ] Implementar testes de integração completos
- [ ] Configurar CI/CD pipeline

## 🤝 Contribuição

1. Fork o projeto
2. Crie uma branch para sua feature (`git checkout -b feature/AmazingFeature`)
3. Commit suas mudanças (`git commit -m 'Add some AmazingFeature'`)
4. Push para a branch (`git push origin feature/AmazingFeature`)
5. Abra um Pull Request

## 📄 Licença

Este projeto está sob a licença MIT. Veja o arquivo `LICENSE` para mais detalhes.
