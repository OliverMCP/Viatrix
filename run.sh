#!/usr/bin/env bash
set -e

PROJECT_DIR="$(cd "$(dirname "$0")" && pwd)"
cd "$PROJECT_DIR"

echo "Clean & Compile Maven Project..."
./mvnw clean compile

JAVA_FX_LIB="$HOME/.m2/repository/org/openjfx"
JAVA_FX_VERSION="17.0.6"

MODULE_PATH="$PROJECT_DIR/target/classes"
MODULE_PATH+=":$JAVA_FX_LIB/javafx-base/$JAVA_FX_VERSION/javafx-base-$JAVA_FX_VERSION.jar"
MODULE_PATH+=":$JAVA_FX_LIB/javafx-controls/$JAVA_FX_VERSION/javafx-controls-$JAVA_FX_VERSION.jar"
MODULE_PATH+=":$JAVA_FX_LIB/javafx-graphics/$JAVA_FX_VERSION/javafx-graphics-$JAVA_FX_VERSION.jar"
MODULE_PATH+=":$JAVA_FX_LIB/javafx-fxml/$JAVA_FX_VERSION/javafx-fxml-$JAVA_FX_VERSION.jar"
MODULE_PATH+=":$PROJECT_DIR/lib/TraaS.jar"

echo "Starting ViatrixApplication..."
java --module-path "$MODULE_PATH" --add-modules javafx.controls,javafx.fxml \
     -m de.fhfrankfurt.viatrix/de.fhfrankfurt.viatrix.ViatrixApplication

echo "Done!"
