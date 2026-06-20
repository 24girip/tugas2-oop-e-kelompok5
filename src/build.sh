#!/bin/bash
javac -cp ".:../lib/*" App.java model/*.java service/*.java repository/*.java handler/*.java exception/*.java database/*.java server/*.java && java -cp ".:../lib/*" App
