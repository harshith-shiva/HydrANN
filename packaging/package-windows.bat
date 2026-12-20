@echo off
setlocal

rem ====================== settings you may need to change ======================
set "APP_NAME=HydrANN"
set "APP_VERSION=1.0.0"
rem Folder that holds the MiniLM files, and the model file your code actually loads.
set "MODEL_SRC=models\all-MiniLM-L6-v2"
set "MODEL_FILE=onnx\model.onnx"
rem =============================================================================

rem Usage:   packaging\package-windows.bat            portable folder + zip  (no extra tools)
rem          packaging\package-windows.bat installer  Start-menu installer   (needs WiX 3.x)

cd /d "%~dp0.."

where jpackage >nul 2>nul || (echo jpackage not found. Install JDK 21 and put its bin folder on PATH. & exit /b 1)
where mvn >nul 2>nul || (echo Maven not found. Put it on PATH. & exit /b 1)
if not exist "%MODEL_SRC%\%MODEL_FILE%" (echo Model file not found: %MODEL_SRC%\%MODEL_FILE% & exit /b 1)
if not exist packaging\hydrann.ico (echo packaging\hydrann.ico is missing. & exit /b 1)

set "MODE=app-image"
if /i "%~1"=="installer" set "MODE=exe"

echo [1/6] Building the jars with Maven...
call mvn -q clean package -DskipTests || goto :fail

echo [2/6] Collecting the jars...
if exist build-input rmdir /s /q build-input
mkdir build-input
copy /y target\lib\*.jar build-input\ >nul || goto :fail
copy /y target\hydrann.jar build-input\ >nul || goto :fail

echo [3/6] Copying the embedding model...
set "MODEL_DST=build-input\models\all-MiniLM-L6-v2"
mkdir "%MODEL_DST%\onnx"
copy /y "%MODEL_SRC%\%MODEL_FILE%" "%MODEL_DST%\%MODEL_FILE%" >nul || goto :fail
for %%F in (tokenizer.json tokenizer_config.json special_tokens_map.json vocab.txt config.json modules.json sentence_bert_config.json) do if exist "%MODEL_SRC%\%%F" copy /y "%MODEL_SRC%\%%F" "%MODEL_DST%\" >nul
if not exist "%MODEL_DST%\tokenizer.json" (echo tokenizer.json not found in %MODEL_SRC% & goto :fail)

echo [4/6] Bundling the tokenizer native library - needs internet this one time...
java "-DDJL_CACHE_DIR=%CD%\build-input\djl-cache" -cp "target\lib\*" packaging\DjlWarmup.java "%MODEL_DST%\tokenizer.json" || goto :fail

echo [5/6] Running jpackage (%MODE%)...
set "EXTRA="
if /i "%MODE%"=="exe" set "EXTRA=--win-menu --win-shortcut --win-dir-chooser --win-per-user-install"
if exist dist rmdir /s /q dist
jpackage --type %MODE% --name %APP_NAME% --app-version %APP_VERSION% ^
  --input build-input --main-jar hydrann.jar --main-class com.hydrann.ui.Launcher ^
  --icon packaging\hydrann.ico --dest dist %EXTRA% ^
  --java-options "-Xmx1g" ^
  --java-options "-Dhydrann.models=$APPDIR\models\all-MiniLM-L6-v2" ^
  --java-options "-DDJL_CACHE_DIR=$APPDIR\djl-cache" || goto :fail

if /i "%MODE%"=="app-image" (
  echo [6/6] Zipping...
  powershell -NoProfile -Command "Compress-Archive -Path 'dist\%APP_NAME%' -DestinationPath 'dist\%APP_NAME%-windows.zip' -Force" || goto :fail
)

echo.
echo Done. Output is in the dist folder.
exit /b 0

:fail
echo.
echo Packaging failed. Read the messages above.
exit /b 1
