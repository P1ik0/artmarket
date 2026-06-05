# Contributing to ArtMarket

Thank you for your interest in contributing!

## Getting Started

1. Fork the repository
2. Clone your fork: `git clone https://github.com/YOUR_USERNAME/artmarket.git`
3. Create a branch: `git checkout -b feat/your-feature`
4. Copy the env file: `cp .env.example .env` and fill in values
5. Start the database: `docker-compose up db -d`
6. Run the app: `./mvnw spring-boot:run`

## Commit Convention

Use [Conventional Commits](https://www.conventionalcommits.org/):

| Prefix | When to use |
|--------|-------------|
| `feat:` | New feature |
| `fix:` | Bug fix |
| `docs:` | Documentation only |
| `refactor:` | Code change without feature/fix |
| `test:` | Adding or fixing tests |
| `chore:` | Build, config, deps |

Example: `feat: add order cancellation endpoint`

## Pull Request Checklist

- [ ] Branch is up to date with `main`
- [ ] Code compiles: `./mvnw compile`
- [ ] Tests pass: `./mvnw test`
- [ ] New endpoints are documented via Swagger (`@Operation`, `@Tag`)
- [ ] Liquibase migration added for any schema changes

## Code Style

- Java 21, no preview features
- Follow existing package structure (`controller`, `service/impl`, `repository`, `entity`, `dto`, `mapper`)
- DTOs for all request/response bodies — never expose entities directly
- Services behind interfaces

## Reporting Issues

Open an issue using the provided templates (bug report or feature request).
