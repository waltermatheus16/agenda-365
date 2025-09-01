# AgendaFácil - Sistema de Agendamento Automatizado

Sistema completo de agendamento automatizado para microempresas, desenvolvido em Spring Boot com sistema de autenticação e controle de acesso por empresa.

## 🚀 Funcionalidades

- **Sistema de Autenticação**: Login e cadastro de usuários
- **Controle por Empresa**: Cada usuário tem acesso apenas aos dados de sua empresa
- **Dashboard Personalizado**: Interface moderna e responsiva
- **Gestão de Agendamentos**: Criação, edição e cancelamento de agendamentos
- **Gestão de Clientes**: Cadastro e controle de clientes
- **Gestão de Serviços**: Definição de serviços e preços
- **Gestão de Profissionais**: Controle de profissionais da empresa
- **Relatórios**: Visualização de estatísticas e atividades

## 🛠️ Tecnologias

- **Backend**: Spring Boot 3.2.0, Spring Security, Spring Data JPA
- **Banco de Dados**: H2 (desenvolvimento)
- **Frontend**: Thymeleaf, Bootstrap 5, Font Awesome
- **Java**: Versão 17

## 📋 Pré-requisitos

- Java 17 ou superior
- Maven 3.6 ou superior

## 🚀 Como Executar

1. **Clone o repositório**
   ```bash
   git clone <url-do-repositorio>
   cd tc
   ```

2. **Execute o projeto**
   ```bash
   mvn spring-boot:run
   ```

3. **Acesse a aplicação**
   - URL: http://localhost:8081
   - Console H2: http://localhost:8081/h2-console

## 👥 Usuários de Exemplo

O sistema vem com 3 empresas e usuários pré-cadastrados para teste:

### Barbearia Silva
- **Email**: admin@barbearia.com
- **Senha**: 123456

### Quadra Esportiva Central
- **Email**: admin@quadra.com
- **Senha**: 123456

### Oficina Mecânica Santos
- **Email**: admin@oficina.com
- **Senha**: 123456

## 🔐 Sistema de Autenticação

### Cadastro
- Acesse `/auth/cadastro` para criar uma nova conta
- O sistema criará automaticamente uma empresa e um usuário administrador
- Cada empresa tem acesso isolado aos seus dados

### Login
- Acesse `/auth/login` para fazer login
- Após o login, você será redirecionado para o dashboard da sua empresa

### Dashboard
- Cada usuário vê apenas os dados de sua empresa
- Interface responsiva com sidebar de navegação
- Estatísticas em tempo real
- Atividades recentes

## 🏗️ Estrutura do Projeto

```
src/main/java/br/com/agendamento/
├── config/          # Configurações (Spring Security, Swagger)
├── controller/      # Controladores REST e Web
├── dto/            # Data Transfer Objects
├── model/          # Entidades JPA
├── repository/     # Repositórios de dados
└── service/        # Lógica de negócio
```

## 📊 Banco de Dados

- **Schema**: `src/main/resources/schema.sql`
- **Dados**: `src/main/resources/data.sql`
- **Configuração**: `src/main/resources/application.properties`

### Tabelas Principais
- `empresas`: Cadastro de empresas
- `usuarios`: Usuários do sistema com controle de acesso
- `clientes`: Clientes das empresas
- `profissionais`: Profissionais das empresas
- `servicos`: Serviços oferecidos
- `agendamentos`: Agendamentos com vínculo à empresa

## 🔒 Segurança

- **Spring Security** com autenticação customizada
- **BCrypt** para hash de senhas
- **Controle de acesso baseado em roles** (ADMIN, PROFISSIONAL, CLIENTE)
- **Isolamento de dados por empresa**

## 🌐 Endpoints Principais

- `/` - Página inicial
- `/auth/login` - Página de login
- `/auth/cadastro` - Página de cadastro
- `/dashboard` - Dashboard principal (requer autenticação)
- `/admin/**` - Área administrativa (requer role ADMIN)

## 📱 Interface

- **Design responsivo** com Bootstrap 5
- **Ícones** do Font Awesome
- **Cores personalizadas** com variáveis CSS
- **Animações** e transições suaves
- **Sidebar** de navegação intuitiva

## 🚧 Desenvolvimento

### Adicionando Novas Funcionalidades
1. Crie a entidade no pacote `model`
2. Crie o repositório no pacote `repository`
3. Crie o serviço no pacote `service`
4. Crie o controlador no pacote `controller`
5. Crie as views no pacote `templates`

### Executando Testes
```bash
mvn test
```

### Build do Projeto
```bash
mvn clean package
```

## 📝 Licença

Este projeto está sob a licença MIT.

## 🤝 Contribuição

Contribuições são bem-vindas! Por favor, abra uma issue ou pull request.

## 📞 Suporte

Para dúvidas ou problemas, abra uma issue no repositório.