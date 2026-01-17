#!/usr/bin/env bash
set -e

PROJECT_DIR="$(cd "$(dirname "$0")" && pwd)"
cd "$PROJECT_DIR"

echo "Clean & Compile Maven Project..."
./mvnw clean compile

M2="$HOME/.m2/repository"
JAVA_FX_LIB="$M2/org/openjfx"
JAVA_FX_VERSION="17.0.12"

MODULE_PATH="$PROJECT_DIR/target/classes"
MODULE_PATH+=":$JAVA_FX_LIB/javafx-base/$JAVA_FX_VERSION/javafx-base-$JAVA_FX_VERSION.jar"
MODULE_PATH+=":$JAVA_FX_LIB/javafx-controls/$JAVA_FX_VERSION/javafx-controls-$JAVA_FX_VERSION.jar"
MODULE_PATH+=":$JAVA_FX_LIB/javafx-graphics/$JAVA_FX_VERSION/javafx-graphics-$JAVA_FX_VERSION.jar"
MODULE_PATH+=":$JAVA_FX_LIB/javafx-fxml/$JAVA_FX_VERSION/javafx-fxml-$JAVA_FX_VERSION.jar"
MODULE_PATH+=":$JAVA_FX_LIB/javafx-swing/$JAVA_FX_VERSION/javafx-swing-17.0.12-win.jar"
MODULE_PATH+=":$M2/org/apache/commons/commons-csv/1.10.0/commons-csv-1.10.0.jar"
MODULE_PATH+=":$M2/com/itextpdf/itextpdf/5.5.13.3/itextpdf-5.5.13.3.jar"
MODULE_PATH+=":$M2/io/github/mkpaz/atlantafx-base/2.1.0/atlantafx-base-2.1.0.jar"
MODULE_PATH+=":$PROJECT_DIR/lib/TraaS.jar"

echo "Starting ViatrixApplication..."
java --module-path "$MODULE_PATH" --add-modules javafx.controls,javafx.fxml \
     -m de.fhfrankfurt.viatrix/de.fhfrankfurt.viatrix.ViatrixApplication

echo "Done!"
