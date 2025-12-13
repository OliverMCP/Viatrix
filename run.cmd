@echo off

rem 1. Build
call .\mvnw.cmd clean package

rem 2. Start with proper JavaFX module path
set FX=%USERPROFILE%\.m2\repository\org/openjfx
set MP=target\classes;^
%FX%\javafx-base\17.0.6\javafx-base-17.0.6-win.jar;^
%FX%\javafx-graphics\17.0.6\javafx-graphics-17.0.6-win.jar;^
%FX%\javafx-controls\17.0.6\javafx-controls-17.0.6-win.jar;^
%FX%\javafx-fxml\17.0.6\javafx-fxml-17.0.6-win.jar;^
lib\TraaS.jar

java --module-path "%MP%" --add-modules javafx.controls,javafx.fxml ^
     -m de.fhfrankfurt.viatrix/de.fhfrankfurt.viatrix.ViatrixApplication

echo Done!
pause
