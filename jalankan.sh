#!/bin/bash
# Compile + jalankan (Linux/Mac). Butuh JDK 11+.
mkdir -p out
javac -encoding UTF-8 -d out $(find src -name "*.java") && java -cp out mlstore.Main file.txt
