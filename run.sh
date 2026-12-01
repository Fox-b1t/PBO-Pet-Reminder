#!/bin/sh
cd "$(dirname "$0")"
javac -encoding UTF-8 -d out -sourcepath src src/app/Main.java && java -cp out app.Main
