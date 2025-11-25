@echo off

mvnw.cmd clean compile

mvnw.cmd exec:java
-Dexec.mainClass="de.fhfrankfurt.viatrix.ViatrixApplication"

pause