# Step 01 — Shared Design Foundation

This patch adds the shared visual system before any individual panel is redesigned.

## Files

- `src/main/java/com/accelerate/coworking/ui/AppTheme.java`
  - Accelerate navy/orange palette
  - fonts, spacing, table sizes, control heights
  - global FlatLaf setup
- `src/main/java/com/accelerate/coworking/ui/SwingStyles.java`
  - reusable styling methods for labels, inputs, buttons, panels, tables, and status messages
- `src/main/java/com/accelerate/coworking/MainJframe.java`
  - uses `AppTheme.install()`
  - starts at 1280x800 with 1100x700 minimum
  - hides the shared sidebar and footer before login
- `pom.xml`
  - fixes the main-class capitalization to `MainJframe`

## Apply safely

Copy the files into the matching paths in your project. Do not run `git add .` yet.

Run:

```bash
git status
mvn clean compile
```

In NetBeans, use **Clean and Build Project** if Maven is managed through the IDE.

## Commit only after the application starts

```bash
git add pom.xml
git add src/main/java/com/accelerate/coworking/MainJframe.java
git add src/main/java/com/accelerate/coworking/ui/AppTheme.java
git add src/main/java/com/accelerate/coworking/ui/SwingStyles.java
git commit -m "[UI] add shared design foundation"
```
