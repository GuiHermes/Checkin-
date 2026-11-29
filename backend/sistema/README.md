# Checkin+

Backend REST em Spring Boot 4 com Java 25, PostgreSQL, Spring Security e JWT. Os contratos completos de autenticação, eventos, inscrições e erros estão em [API.md](API.md).

## Executar localmente

Com PostgreSQL ativo e banco `checkin_plus` criado, entre em `backend/sistema` e inicie:

```powershell
.\mvnw.cmd spring-boot:run
```

A conexão padrão está em `src/main/resources/application.properties` e usa `jdbc:postgresql://localhost:5432/checkin_plus`, usuário `postgres` e senha `postgres`. Sobrescreva com `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` e `DB_DRIVER` conforme o ambiente.

Defina também um segredo JWT próprio fora do desenvolvimento local:

```powershell
$bytes = New-Object byte[] 32
[System.Security.Cryptography.RandomNumberGenerator]::Fill($bytes)
$env:JWT_SECRET_BASE64 = [Convert]::ToBase64String($bytes)
```

O frontend pode ser iniciado em `frontend` com `npm run dev`. A URL padrão da API é `http://localhost:8080/api`; configure `VITE_API_URL` se ela estiver em outro endereço.

## Migração dos dados existentes

No primeiro início, o Hibernate adiciona as novas tabelas/colunas sem apagar as tabelas existentes, depois os participantes antigos são convertidos em contas e inscrições mantendo os hashes BCrypt. O processo é idempotente. Eventos antigos que não têm proprietário identificável são mantidos e continuam públicos para leitura; eles ficam sem gerenciamento de proprietário até serem atribuídos de forma administrativa.

## Testes

```powershell
.\mvnw.cmd test
```

Os testes usam H2 em memória, sem alterar o PostgreSQL local.
