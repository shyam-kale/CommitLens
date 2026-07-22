# CommitLens

A GitHub-like code review platform: repositories, pull requests, line-level diffs,
inline review comments, approvals, and CI status checks.

## Architecture

CommitLens is split into three independently deployable services:

| Service | Stack | Responsibility |
|---|---|---|
| `core-api` | Java 17 / Spring Boot | Auth, repositories, branches, pull requests, reviews, comments, checks. Source of truth backed by MySQL. |
| `diff-service` | Python 3.12 / FastAPI | Computes structured, syntax-highlighted, line-level diffs. Stateless and horizontally scalable. |
| `frontend` | React 18 / TypeScript / Tailwind | Repository browser, PR list, diff viewer with inline commenting, review workflow UI. |

`core-api` calls `diff-service` over HTTP for any pull request's file diffs, keeping
the diffing/highlighting logic isolated from the transactional core.

```
frontend  --->  core-api  --->  diff-service
                   |
                   v
                 MySQL
```

## Repository layout

```
commitlens/
├── core-api/         Spring Boot service (Maven project)
├── diff-service/      FastAPI service
├── frontend/           React + TypeScript app (Vite)
├── k8s/                 Kubernetes manifests
├── ci/github-actions/    CI/CD pipeline
└── docker-compose.yml    Local development stack
```

## Running locally with Docker Compose

Requires Docker and Docker Compose.

```bash
docker compose up --build
```

This starts MySQL, `diff-service` (port 8000), `core-api` (port 8080), and the
frontend (port 3000, proxies `/api` to `core-api`).

Once running:
- Frontend: http://localhost:3000
- core-api Swagger UI: http://localhost:8080/swagger-ui.html
- diff-service docs: http://localhost:8000/docs

## Running services individually (development)

### core-api
```bash
cd core-api
mvn spring-boot:run
```
Requires a running MySQL instance matching the connection settings in
`src/main/resources/application.yml` (or override via `DB_HOST`, `DB_USER`,
`DB_PASSWORD` environment variables). Flyway migrations run automatically on
startup.

### diff-service
```bash
cd diff-service
pip install -r requirements.txt
uvicorn app.main:app --reload
```

### frontend
```bash
cd frontend
npm install
npm run dev
```
The Vite dev server proxies `/api` requests to `http://localhost:8080` by default
(see `vite.config.ts`).

## Running tests

```bash
# Java
cd core-api && mvn test

# Python
cd diff-service && pytest app/tests -v

# Frontend
cd frontend && npx tsc -b && npm run build
```

## Deploying to Kubernetes

Manifests live in `k8s/`, applied in order:

```bash
kubectl apply -f k8s/00-namespace.yaml
kubectl apply -f k8s/01-config.yaml   # edit the Secret values first!
kubectl apply -f k8s/02-mysql.yaml
kubectl apply -f k8s/03-diff-service.yaml
kubectl apply -f k8s/04-core-api.yaml
kubectl apply -f k8s/05-frontend.yaml
kubectl apply -f k8s/06-ingress.yaml
```

`diff-service` has a HorizontalPodAutoscaler (2–8 replicas, CPU-based) since it's
the most compute-intensive component under heavy review traffic.

## CI/CD

`ci/github-actions/ci-cd.yml` defines the pipeline: run unit tests for all three
services in parallel, build and push Docker images to GHCR on merge to `main`,
then roll out new image tags to the Kubernetes deployments. Adapt the deploy
job if you use Jenkins/GitLab CI instead — the test and build stages are
CI-platform agnostic.

## API overview

All endpoints are served by `core-api` under `/api`:

- `POST /api/auth/register`, `POST /api/auth/login`
- `GET/POST /api/repositories`, `GET /api/repositories/{id}/branches`
- `GET/POST /api/repositories/{repositoryId}/pulls`
- `GET /api/repositories/{repositoryId}/pulls/{number}/diff`
- `POST /api/repositories/{repositoryId}/pulls/{number}/merge`
- `GET/POST /api/pulls/{pullRequestId}/reviews`
- `GET/POST /api/pulls/{pullRequestId}/comments`
- `GET/PUT /api/pulls/{pullRequestId}/checks`

Full interactive documentation is available via Swagger UI at
`/swagger-ui.html` once `core-api` is running.

## Notes on scope

This is a from-scratch implementation intended as a strong starting point, not
a byte-for-byte GitHub clone:
- Pull requests store explicit before/after file content snapshots rather than
  integrating with a real Git object database (no `isomorphic-git`/`jgit`).
  Swapping in real Git plumbing would mean replacing `PullRequestFile` storage
  and the merge routine in `PullRequestService`, without touching the API
  surface or the diff-service.
- Merges write a synthetic commit SHA to record the merge event; wire in a real
  Git backend to produce actual merge commits.
- CI check results are received via a simple upsert endpoint
  (`PUT /api/pulls/{id}/checks`), meant to be called from a webhook or CI job
  step (e.g. `curl` from a GitHub Actions/Jenkins job).
