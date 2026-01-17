@echo off

rem 1. Build
call .\mvnw.cmd clean package

rem 2. Start with proper JavaFX module path
set M2=%USERPROFILE%\.m2\repository
set FX=%USERPROFILE%\.m2\repository\org/openjfx
set MP=target\classes;^
%FX%\javafx-base\17.0.12\javafx-base-17.0.12-win.jar;^
%FX%\javafx-graphics\17.0.12\javafx-graphics-17.0.12-win.jar;^
%FX%\javafx-controls\17.0.12\javafx-controls-17.0.12-win.jar;^
%FX%\javafx-fxml\17.0.12\javafx-fxml-17.0.12-win.jar;^
%FX%\javafx-swing\17.0.12\javafx-swing-17.0.12-win.jar;^
%M2%\org\apache\commons\commons-csv\1.10.0\commons-csv-1.10.0.jar;^
%M2%\com\itextpdf\itextpdf\5.5.13.3\itextpdf-5.5.13.3.jar;^
%M2%\io\github\mkpaz\atlantafx-base\2.1.0\atlantafx-base-2.1.0.jar;^
lib\TraaS.jar

java --module-path "%MP%" --add-modules javafx.controls,javafx.fxml ^
     -m de.fhfrankfurt.viatrix/de.fhfrankfurt.viatrix.ViatrixApplication

echo Done!
pause
