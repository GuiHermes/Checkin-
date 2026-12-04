# Checkin+

O Checkin+ é uma aplicação para organizar eventos. Com ela, usuários podem divulgar eventos, informar data, local e número de vagas, e os participantes podem se inscrever e acompanhar suas inscrições.

## Integrantes

- Evelyn Gregorio Machado
- Matheus Rodrigues Daniel
- Guilherme Hermes
- Hian Oliveira

## O que você precisa

- Java 25
- Node.js e npm
- PostgreSQL instalado e em execução

## Como iniciar

Na primeira execução, crie o banco de dados `checkin_plus` no PostgreSQL. As configurações padrão usam o usuário `postgres` e a senha `postgres`. Se necessário, ajuste usuário e senha em `backend/sistema/src/main/resources/application.properties`.

Abra dois terminais na pasta do projeto.

**Terminal 1 — iniciar a API:**

```powershell
cd backend\sistema
.\mvnw.cmd spring-boot:run
```

**Terminal 2 — iniciar o site:**

```powershell
cd frontend
npm install
npm run dev
```

Abra no navegador o endereço informado pelo Vite, geralmente `http://localhost:5173`. Deixe os dois terminais abertos enquanto estiver usando o sistema. Para encerrar, pressione `Ctrl+C` em cada terminal.

## Como usar

1. Crie uma conta e entre no sistema.
2. Acesse **Eventos** para ver os eventos disponíveis.
3. Para organizar um evento, escolha **Criar evento** e informe os dados solicitados.
4. Para participar, abra um evento e faça sua inscrição.
5. Consulte ou cancele suas inscrições em **Minhas inscrições**.

Quem criou um evento pode editá-lo, excluí-lo e consultar seus participantes. É necessário estar conectado para criar eventos ou fazer inscrições.

## Tecnologias

Frontend em React e Vite. Backend em Java com Spring Boot. Os dados são armazenados em PostgreSQL.
