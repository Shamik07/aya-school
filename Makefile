SHELL := /bin/sh
export CARGO_INCREMENTAL ?= 0
export CARGO_PROFILE_DEV_DEBUG ?= 0
export CARGO_PROFILE_TEST_DEBUG ?= 0

.PHONY: help check check-wave1 check-guardrails check-contracts check-contracts-frozen check-proto check-conformance check-integration proto dev check-site check-docs-portal build-pdfs check-web-react check-flutter build-flutter-web-hosted release-macos check-php check-android check-rust check-fastapi check-aya-cli install-hooks

help:
	@printf "Aya Unified Polyglot Monorepo Commands:\n"
	@printf "  make check-guardrails       Run architecture, token, logging, and doc guardrails\n"
	@printf "  make check-contracts        Validate Wave 1 OpenAPI, env spec, UI flows, and conformance suite\n"
	@printf "  make check-contracts-frozen Require frozen spec/openapi/aya-v1.yaml (Stage 1+ gate)\n"
	@printf "  make check-conformance      Run Wave 1 black-box HTTP conformance against PHP + MySQL 8.4\n"
	@printf "  make check-proto            Verify Wave 2 Web Protobuf bindings match Rust proto\n"
	@printf "  make check-site             Lint, typecheck, test, and build site/ (aya.shamik.app landing)\n"
	@printf "  make check-docs-portal      Build and verify docs-portal/ (count parity, CSP, Chrome smoke)\n"
	@printf "  make build-pdfs             Rebuild printable guide PDFs via scripts/build-guide-pdfs.py\n"
	@printf "  make check-web-react        Lint, typecheck, test, and build stacks/web/react/\n"
	@printf "  make check-flutter          Format, analyze, and test stacks/flutter/ + aya_ui\n"
	@printf "  make build-flutter-web-hosted Build hosted Flutter Web bundle (/app/, AYA_DEMO_SHOWCASE=true)\n"
	@printf "  make release-macos          Build macOS DMG locally at zero CI cost (dist/aya-macos*.dmg)\n"
	@printf "  make check-php              Syntax & PHPStan checks for stacks/backend/php/\n"
	@printf "  make check-android          Unit tests, debug APK build & lint for stacks/mobile/android-native/\n"
	@printf "  make check-rust             Format, clippy, and tests for stacks/backend/rust/\n"
	@printf "  make check-aya-cli          Format, clippy, and tests for tools/aya-cli/\n"
	@printf "  make check-fastapi          Ruff, mypy, and zero-skip pytest for stacks/backend/fastapi/\n"
	@printf "  make check-integration      Run disposable PostgreSQL integration tests (Wave 2 Rust)\n"
	@printf "  make check-wave1            Run full Wave 1 local verification suite\n"
	@printf "  make proto                  Regenerate stacks/web/react Protobuf bindings\n"
	@printf "  make install-hooks          Configure Git to run .githooks/pre-commit\n"

install-hooks:
	chmod +x .githooks/pre-commit
	git config core.hooksPath .githooks

check-guardrails:
	bun test scripts/check-guardrails.test.ts scripts/check-contracts.test.ts
	bun scripts/check-guardrails.ts

proto:
	bun scripts/proto-gen.ts

check-proto:
	bun scripts/proto-gen.ts --check

check-contracts:
	bun scripts/check-contracts.ts

check-contracts-frozen:
	bun scripts/check-contracts.ts --require-frozen

check-conformance:
	bun scripts/run-db-tests.ts --php-mysql

check-integration:
	bun scripts/run-db-tests.ts

check-site:
	cd site && bun run lint && bun run typecheck && bun run test && bun run build

check-docs-portal:
	cd docs-portal && bun run build && bun run verify

build-pdfs:
	python3 scripts/build-guide-pdfs.py

check-web-react:
	cd stacks/web/react && bun run lint && bun run typecheck && bun run test && bun run build

check-flutter:
	cd stacks/flutter && \
		for pkg in packages/*_ui; do \
			(cd "$$pkg/example" && fvm flutter pub get --enforce-lockfile >/dev/null 2>&1 || fvm flutter pub get >/dev/null) || exit 1; \
		done && \
		fvm dart format --output=none --set-exit-if-changed lib test integration_test packages/*_ui/lib packages/*_ui/test packages/*_ui/example/lib && \
		fvm flutter analyze && \
		for pkg in packages/*_ui; do fvm dart analyze "$$pkg" || exit 1; done && \
		fvm flutter test && \
		for pkg in packages/*_ui; do fvm flutter test "$$pkg/test" || exit 1; done

build-flutter-web-hosted:
	cd stacks/flutter && fvm flutter build web --release --base-href /app/ --dart-define=AYA_API_BASE_URL=https://aya.shamik.app --dart-define=AYA_DEMO_SHOWCASE=true

release-macos:
	bash scripts/release-macos.sh

check-php:
	@if command -v php >/dev/null 2>&1 && [ -x stacks/backend/php/vendor/bin/phpstan ]; then \
		dirs="stacks/backend/php/app stacks/backend/php/public"; \
		[ -d stacks/backend/php/src ] && dirs="$$dirs stacks/backend/php/src"; \
		jobs="$$(nproc 2>/dev/null || sysctl -n hw.ncpu 2>/dev/null || echo 4)"; \
		find $$dirs -name "*.php" -print0 | xargs -0 -P "$$jobs" -n1 php -l >/dev/null && \
		(cd stacks/backend/php && vendor/bin/phpstan analyse --no-progress --memory-limit=512M); \
	else \
		docker run --rm -v "$$PWD/stacks/backend/php:/app:ro" php:8.4-cli-alpine sh -c 'dirs="/app/app /app/public"; [ -d /app/src ] && dirs="$$dirs /app/src"; find $$dirs -name "*.php" -print0 | xargs -0 -P "$$(nproc)" -n1 php -l >/dev/null' && \
		docker build --target dev -t aya-php-dev-check stacks/backend/php >/dev/null && \
		docker run --rm aya-php-dev-check vendor/bin/phpstan analyse --no-progress --memory-limit=512M; \
	fi

check-android:
	@if [ -z "$${JAVA_HOME:-}" ] && [ -d /opt/homebrew/Cellar/openjdk@17/17.0.19/libexec/openjdk.jdk/Contents/Home ]; then \
		export JAVA_HOME=/opt/homebrew/Cellar/openjdk@17/17.0.19/libexec/openjdk.jdk/Contents/Home; \
	fi; \
	cd stacks/mobile/android-native && ./gradlew testDebugUnitTest assembleDebug lintDebug

check-rust:
	cd stacks/backend/rust && cargo fmt --check && cargo clippy --locked --all-targets -- -D warnings && cargo test --locked

check-aya-cli:
	cmp -s tools/aya-cli/install.sh site/public/install.sh
	cmp -s tools/aya-cli/install.ps1 site/public/install.ps1
	cd tools/aya-cli && cargo fmt --check && cargo clippy --locked --all-targets -- -D warnings && cargo test --locked

check-fastapi:
	cd stacks/backend/fastapi && \
		uv run --locked ruff format --check src tests && \
		uv run --locked ruff check src tests && \
		uv run --locked mypy && \
		uv run --locked pytest -q --junitxml=/tmp/aya-fastapi-junit.xml && \
		uv run --locked python -c "import xml.etree.ElementTree as ET, sys; root=ET.parse('/tmp/aya-fastapi-junit.xml').getroot(); suites=[root] if root.tag=='testsuite' else list(root.findall('testsuite')); total=sum(int(s.get('tests',0)) for s in suites); skipped=sum(int(s.get('skipped',0)) for s in suites); sys.exit(0 if total>0 and skipped==0 else f'zero-skip gate failed: total={total}, skipped={skipped}')"

check-wave1: check-guardrails check-contracts-frozen check-php check-site check-flutter check-android check-conformance

check: check-guardrails check-contracts check-site check-php check-flutter

dev:
	bun scripts/dev.ts
