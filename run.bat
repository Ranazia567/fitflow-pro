@echo off
:: ── Run the compiled SMS application ─────────────────────────────────────────
java -cp "out;lib\sqlite-jdbc-3.39.3.0.jar" com.sms.Main
pause
