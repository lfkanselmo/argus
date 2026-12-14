.PHONY: test test-api test-web lint format verify

test: test-api test-web

test-api:
	cd api && ./mvnw -B -q verify

test-web:
	cd web && npm test -- --no-watch

lint:
	cd api && ./mvnw -B -q spotless:check
	cd web && npm run lint

format:
	cd api && ./mvnw -B -q spotless:apply
	cd web && npx prettier --write .

verify: lint test
	cd web && npm run build
