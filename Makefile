.PHONY: help test validate build compose-up compose-down compose-logs compose-clean smoke render helm-lint
help:
	@grep -E '^[a-zA-Z_-]+:.*' Makefile | sed 's/:.*//'

test:
	mvn -B -f application/backend/pom.xml verify
	cd application/frontend && npm ci --ignore-scripts && npm test && npm run build

validate:
	bash ci/scripts/validate.sh

build:
	docker compose build

compose-up:
	docker compose up --build -d

down compose-down:
	docker compose down

compose-logs:
	docker compose logs --follow

compose-clean:
	docker compose down -v --remove-orphans

smoke:
	curl --fail --silent http://localhost:8080/healthz
	curl --fail --silent http://localhost:8080/api/members >/dev/null

render: validate
	bash ci/scripts/render-all.sh

helm-lint:
	@for chart in helm/charts/*; do helm lint "$$chart"; done
