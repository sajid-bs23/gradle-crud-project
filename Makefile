.PHONY: help build test coverage clean run

GRADLE ?= ./gradlew

help:
	@echo "Available commands:"
	@echo "  make build          - Build the project (compile and package)"
	@echo "  make test           - Run test suite"
	@echo "  make coverage       - Run tests and generate coverage reports (XML + HTML) for SonarQube"
	@echo "  make run            - Run the Spring Boot application"
	@echo "  make clean          - Clean build artifacts and generated files"

# Build the project
build:
	$(GRADLE) build -x test

# Run tests
test:
	$(GRADLE) test

# Generate coverage report in SonarQube format (XML) and HTML
# Note: Coverage report is generated even if tests fail
coverage:
	@echo "Running tests (coverage will be generated even if tests fail)..."
	@$(GRADLE) test --continue || true
	@echo "Generating coverage report..."
	@$(GRADLE) jacocoTestReport || true
	@if [ -f build/reports/jacoco/test/jacoco.xml ]; then \
		echo "✅ Coverage report generated:"; \
		echo "  - XML (SonarQube): build/reports/jacoco/test/jacoco.xml"; \
		echo "  - HTML: build/reports/jacoco/test/html/index.html"; \
	else \
		echo "⚠️  Warning: Coverage report not found."; \
		exit 1; \
	fi

# Run the application
run:
	$(GRADLE) bootRun

# Clean build artifacts
clean:
	$(GRADLE) clean
	rm -rf build/
	rm -rf .gradle/

