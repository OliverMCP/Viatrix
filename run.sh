#!/usr/bin/env bash
# Build the project
./mvnw clean compile
-Dexec.mainClass="de.fhfrankfurt.viatrix.ViatrixApplication"