# Contributing

This is a personal learning repository, but suggestions and fixes are welcome.

1. Open an issue first for anything larger than a typo.
2. Branch from `main`, keep one topic per pull request.
3. Keep examples simple enough to learn from; explain the "why" in a comment or the docs.
4. Run `./mvnw test -Dsuite=suites/unit.xml` and, for page or test changes, `./mvnw test -Dsuite=suites/smoke.xml`.
5. Never commit passwords, tokens or real personal data. The demo's public login is the only exception.

Code style: 4-space indentation (see `.editorconfig`), descriptive names, no commented-out code.
