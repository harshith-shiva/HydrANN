# Packaging HydrANN as a desktop app

## Build a Windows app (portable folder + zip)
1. Install JDK 21 and Maven, and make sure `jpackage` and `mvn` work in a terminal.
2. Make sure `models\all-MiniLM-L6-v2\onnx\model.onnx` and `tokenizer.json` exist (adjust `MODEL_FILE` at the top of the script if your code loads a different file).
3. Run `packaging\package-windows.bat`. Output: `dist\HydrANN\HydrANN.exe` and `dist\HydrANN-windows.zip`.
4. Optional Start-menu installer: install WiX Toolset 3.x, then run `packaging\package-windows.bat installer`.

The build needs internet once, to fetch the tokenizer's native library into the app. The finished app does not.

## Where the installed app keeps your data
`C:\Users\<you>\.hydrann\` holds `data\raw-docs` (your PDFs), `data\persisted-index` (the index) and `hydrann.log` (errors and output).
When developing from the project folder the paths are unchanged.

## Release on GitHub
Push a tag such as `v1.0.0`. The workflow in `.github/workflows/release.yml` builds Windows, macOS and Linux zips and attaches them to a GitHub Release.

## Test before you share
1. Disconnect from the internet and rename `C:\Users\<you>\.djl.ai`, then start `HydrANN.exe`. It should still load and search.
2. Add a PDF, search, close the app, reopen it, and search again.
3. If something fails, read `C:\Users\<you>\.hydrann\hydrann.log`.
