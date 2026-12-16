# Build Skydive Lite from an Android phone

This project is an independent starter prototype, not the official Skydive product.

## Cloud build with GitHub Codespaces + Actions
1. In Chrome, open https://github.com and sign in (create a free account if needed).
2. Create a new public or private repository named `SkydiveLite` and initialize it with a README.
3. Open the repository's Code menu, choose Codespaces, then create a codespace on `main`.
4. In the Codespaces browser editor, use the Explorer's Upload Files option to upload this ZIP into the workspace root.
5. Open Terminal > New Terminal and run:

   ```bash
   unzip -o SkydiveLite_Android_Source.zip -d .
   ```

6. If the ZIP was uploaded with a different name, use that exact name in the unzip command.
7. Commit and push the project files:

   ```bash
   git add .
   git commit -m "Add Skydive Lite Android project"
   git push
   ```

8. On the repository page, open Actions. Select `Build Skydive Lite APK` and press Run workflow if it has not started automatically.
9. When the run is green, open it, scroll to Artifacts, and download `SkydiveLite-debug-apk`.
10. Extract the downloaded artifact ZIP on your phone and install `app-debug.apk`.

## Notes
- The GitHub Actions workflow installs Java 17, Android SDK 35 and Gradle 8.9, then builds the debug APK.
- GitHub may require account verification or offer limited free Codespaces usage; availability and quotas can change.
- This prototype requires you to enable its Accessibility Service manually. Review the permissions and keep control of consequential actions.
