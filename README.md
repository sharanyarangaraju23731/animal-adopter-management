# Animal Adoption Management System

This version adds the missing desktop CRUD and approval-review features while preserving the existing Oracle schema, credentials, and JDBC driver.

## Implemented

- **Animals:** Add, edit, delete, refresh, and list animals. The form validates required fields, age, care hours, enums, status, rescue date, and animal-specific flags.
- **Adopters:** Add, edit, delete, refresh, and list adopters. The form supports `ANY` preferences, validates hours from 0–24, and reports duplicate-email errors from Oracle.
- **Adoption applications:** Double-click an application or select it and choose **Review / Update Selected**. The review form updates status, compatibility score (0–100), and remarks in Oracle.
- The compiled `bin/` directory has been rebuilt from `src/` using Java 21, JavaFX, and the bundled `lib/ojdbc11.jar`.

## Database

The existing connection remains in `src/adoption/util/DatabaseConnection.java`:

- URL: `jdbc:oracle:thin:@//localhost:1521/XEPDB1`
- User: `animal_adoption`
- Password: `animal123`

Run `Database.sql` in the configured Oracle schema if the tables do not already exist.

## Run on Linux

Install Java 21 and JavaFX, then run:

```bash
chmod +x run.sh
./run.sh
```

If JavaFX is installed somewhere else, set `JAVAFX_PATH` to the directory containing the JavaFX jars:

```bash
JAVAFX_PATH=/path/to/javafx-sdk/lib ./run.sh
```

For VS Code, open this folder as a Java project. The Oracle driver is included in `lib/ojdbc11.jar`; configure the JavaFX SDK path in `.vscode/settings.json` if it differs from the original Windows path.
